use master;
go
if db_id('tetris') is null
    create database tetris;
go
use tetris;
go
-- 1. tables
-- độ khó
if object_id('dbo.difficulty', 'u') is null
create table dbo.difficulty (
    id tinyint not null primary key,
    name nvarchar(10) not null unique,
    start_level int not null check (start_level between 1 and 20)
);
go
-- người chơi
if object_id('dbo.player', 'u') is null
create table dbo.player (
    id int identity(1,1) not null primary key,
    name nvarchar(12) not null unique check (len(ltrim(rtrim(name))) > 0),
    created_at datetime2(0) not null default sysdatetime(),
    last_played datetime2(0) null
);
go
-- ván chơi
if object_id('dbo.game', 'u') is null
create table dbo.game (
    id int identity(1,1) not null primary key,
    player_id int null references dbo.player(id) on delete set null,
    difficulty_id tinyint not null references dbo.difficulty(id),
    start_level int not null,
    score bigint not null,
    level int not null,
    lines int not null,
    tetrises int not null default 0,
    max_combo int not null default 0,
    duration int not null default 0,
    ended_at datetime2(0) not null default sysdatetime(),
    saved bit not null default 0,
    check (score >= 0 and lines >= 0 and tetrises >= 0 and max_combo >= 0 and duration >= 0),
    check (level >= start_level and start_level >= 1),
    check (tetrises * 4 <= lines),
    check (saved = 0 or player_id is not null)
);
go
-- chỉ mục
if not exists (select 1 from sys.indexes where name = 'ix_game_score')
    create index ix_game_score on dbo.game (saved, score desc, id) include (player_id, level, lines, ended_at);
go
if not exists (select 1 from sys.indexes where name = 'ix_game_player')
    create index ix_game_player on dbo.game (player_id);
go
-- cài đặt
if object_id('dbo.setting', 'u') is null
create table dbo.setting (
    name varchar(30) not null primary key,
    value nvarchar(500) not null,
    updated_at datetime2(0) not null default sysdatetime()
);
go
if col_length('dbo.setting', 'value') < 1000
    alter table dbo.setting alter column value nvarchar(500) not null;
go

-- 2. data
begin
    merge dbo.difficulty as d
    using (values (cast(0 as tinyint), 'easy', 1), (cast(1 as tinyint), 'normal', 3), (cast(2 as tinyint), 'hard', 6)) as s (id, name, start_level)
    on d.id = s.id
    when matched then update set name = s.name, start_level = s.start_level
    when not matched then insert (id, name, start_level) values (s.id, s.name, s.start_level);
end;
go

-- 3. views
-- bảng xếp hạng (top 10)
create or alter view dbo.leaderboard as
select top (10)
    row_number() over (order by g.score desc, g.id) as rank,
    g.id as game_id, p.name, g.score, g.level, g.lines, g.tetrises,
    d.name as difficulty, g.duration, g.ended_at
from dbo.game g
join dbo.player p on p.id = g.player_id
join dbo.difficulty d on d.id = g.difficulty_id
where g.saved = 1
order by g.score desc, g.id;
go
-- thống kê người chơi
create or alter view dbo.player_stats as
select p.id, p.name,
    count(g.id) as games,
    isnull(max(g.score), 0) as best_score,
    isnull(max(g.level), 0) as best_level,
    isnull(sum(g.lines), 0) as total_lines,
    isnull(sum(g.tetrises), 0) as total_tetrises,
    isnull(sum(g.duration), 0) as total_time,
    p.created_at, p.last_played
from dbo.player p
left join dbo.game g on g.player_id = p.id
group by p.id, p.name, p.created_at, p.last_played;
go

-- 4. trigger
-- cập nhật lần chơi cuối
create or alter trigger dbo.tr_last_played
on dbo.game
after insert, update
as
begin
    set nocount on;
    update p
    set last_played = x.last
    from dbo.player p
    join (select player_id, max(ended_at) as last from inserted where player_id is not null group by player_id) x on x.player_id = p.id
    where p.last_played is null or p.last_played < x.last;
end;
go

-- 5. procedures
-- ghi ván chơi (game over)
create or alter procedure dbo.sp_save_game
    @difficulty_id tinyint,
    @start_level int,
    @score bigint,
    @level int,
    @lines int,
    @tetrises int,
    @max_combo int,
    @duration int,
    @game_id int output
as
begin
    set nocount on;
    insert into dbo.game (difficulty_id, start_level, score, level, lines, tetrises, max_combo, duration)
    values (@difficulty_id, @start_level, @score, @level, @lines, @tetrises, @max_combo, @duration);
    set @game_id = scope_identity();
end;
go
-- lưu điểm vào bảng xếp hạng
create or alter procedure dbo.sp_save_score
    @game_id int,
    @name nvarchar(12),
    @rank int output
as
begin
    set nocount on;
    set xact_abort on;
    set @name = ltrim(rtrim(@name));
    if @name = '' or not exists (select 1 from dbo.game where id = @game_id)
        throw 50001, 'empty name or game not found.', 1;
    begin transaction;
    declare @player_id int = (select id from dbo.player with (updlock, holdlock) where name = @name);
    if @player_id is null
    begin
        insert into dbo.player (name) values (@name);
        set @player_id = scope_identity();
    end;
    update dbo.game set player_id = @player_id, saved = 1 where id = @game_id;
    commit transaction;
    declare @score bigint = (select score from dbo.game where id = @game_id);
    set @rank = 1 + (select count(*) from dbo.game where saved = 1 and (score > @score or (score = @score and id < @game_id)));
end;
go
-- lấy bảng xếp hạng
create or alter procedure dbo.sp_get_leaderboard
as
begin
    set nocount on;
    select rank, name, score, level, lines, cast(ended_at as date) as day
    from dbo.leaderboard
    order by rank;
end;
go
-- xóa bảng xếp hạng (giữ lịch sử ván)
create or alter procedure dbo.sp_clear_leaderboard
as
begin
    set nocount on;
    update dbo.game set saved = 0 where saved = 1;
end;
go
-- lưu cài đặt
create or alter procedure dbo.sp_save_setting
    @name varchar(30),
    @value nvarchar(500)
as
begin
    set nocount on;
    merge dbo.setting as d
    using (select @name as name, @value as value) as s on d.name = s.name
    when matched then update set value = s.value, updated_at = sysdatetime()
    when not matched then insert (name, value) values (s.name, s.value);
end;
go

-- 6. queries
use tetris;
go
-- bảng xếp hạng
select * from dbo.leaderboard order by rank;
-- thống kê người chơi
select * from dbo.player_stats order by best_score desc;
-- 20 ván gần nhất
select top (20) g.id, isnull(p.name, '(unsaved)') as name, g.score, g.level, g.lines, d.name as difficulty, g.duration, g.ended_at
from dbo.game g
left join dbo.player p on p.id = g.player_id
join dbo.difficulty d on d.id = g.difficulty_id
order by g.ended_at desc;
-- theo độ khó
select d.name as difficulty, count(g.id) as games, avg(g.score) as avg_score, max(g.score) as best_score
from dbo.difficulty d
left join dbo.game g on g.difficulty_id = d.id
group by d.id, d.name
order by d.id;
-- cài đặt
select * from dbo.setting order by name;
-- 7. tài khoản db
use master;
go
if not exists (select 1 from sys.server_principals where name = 'nhom16')
    create login nhom16 with password = 'tetris@2026', default_database = tetris, check_policy = off;
go
use tetris;
go
if not exists (select 1 from sys.database_principals where name = 'nhom16')
    create user nhom16 for login nhom16;
alter role db_datareader add member nhom16;
alter role db_datawriter add member nhom16;
grant execute to nhom16;
go
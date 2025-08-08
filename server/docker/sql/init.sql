use employees;

create table if not exists employee (
    id integer not null,
    name varchar(255),
    primary key (id)
);

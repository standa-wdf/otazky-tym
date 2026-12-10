-- Ukázková data jen pro DEV a TEST (profil prod tuto složku nenačítá). Vloží se jen do prázdné tabulky.
insert into question (text, author, votes, created_at)
select * from (values
    ('Jaký je rozdíl mezi merge a rebase?', 'Jana', 5, current_timestamp),
    ('Bude CI u semestrální práce povinná?', 'anonym', 3, current_timestamp),
    ('Může agent schválit vlastní pull request?', 'Petr', 1, current_timestamp)
) as ukazka
where not exists (select 1 from question);

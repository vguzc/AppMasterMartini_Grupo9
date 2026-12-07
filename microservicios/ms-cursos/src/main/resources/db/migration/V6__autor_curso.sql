-- M17: autor de cada curso (id de ms-usuarios). NULL = curso de Master Martini (los 7 semilla): solo un ADMIN lo edita o borra.
ALTER TABLE cursos ADD COLUMN autor_id BIGINT NULL;

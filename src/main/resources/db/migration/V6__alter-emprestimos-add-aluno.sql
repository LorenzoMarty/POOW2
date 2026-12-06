ALTER TABLE emprestimos ADD COLUMN aluno_id BIGINT;
ALTER TABLE emprestimos ADD CONSTRAINT fk_emprestimos_on_aluno FOREIGN KEY (aluno_id) REFERENCES alunos (id);

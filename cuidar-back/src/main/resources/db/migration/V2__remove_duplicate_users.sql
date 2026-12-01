DELETE FROM tb_user duplicate
USING tb_user original
WHERE duplicate.email = original.email
  AND duplicate.id > original.id;

ALTER TABLE tb_user
    ADD CONSTRAINT uk_tb_user_email UNIQUE (email);

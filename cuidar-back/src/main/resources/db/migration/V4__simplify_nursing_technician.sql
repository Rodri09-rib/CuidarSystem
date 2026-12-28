ALTER TABLE tb_nursing_technician
    ADD COLUMN password VARCHAR(255) NOT NULL DEFAULT '';

ALTER TABLE tb_nursing_technician
    DROP COLUMN birth_date;

ALTER TABLE tb_nursing_technician
    DROP COLUMN gender;

ALTER TABLE tb_nursing_technician
    DROP COLUMN cpf;

ALTER TABLE tb_nursing_technician
    DROP COLUMN phone;

ALTER TABLE tb_nursing_technician
    DROP COLUMN address;

ALTER TABLE tb_nursing_technician
    DROP COLUMN coren_registration;

ALTER TABLE tb_nursing_technician
    DROP COLUMN active;

ALTER TABLE tb_nursing_technician
    DROP COLUMN created_at;

ALTER TABLE tb_nursing_technician
    DROP COLUMN updated_at;

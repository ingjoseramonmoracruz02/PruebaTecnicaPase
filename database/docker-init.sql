-- Usado solo por docker-compose: se conecta a la PDB y ejecuta el script principal
ALTER SESSION SET CONTAINER = FREEPDB1;
@/opt/database/script.sql

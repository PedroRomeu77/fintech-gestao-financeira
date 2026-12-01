-- Consultas somente de leitura para comparar a instância FIAP com o PDF entregue.
-- Não cria, altera ou remove tabelas.
SELECT table_name, column_id, column_name, data_type, data_length,
       char_length, data_precision, data_scale, nullable, data_default
FROM user_tab_columns
WHERE table_name IN (
    'T_FIN_USUARIO', 'T_FIN_CATEGORIA', 'T_FIN_BANCO', 'T_FIN_DIVIDA_EXT',
    'T_RECEITA', 'T_DESPESA', 'T_FIN_INVESTIMENTO'
)
ORDER BY table_name, column_id;

SELECT c.table_name, c.constraint_name, c.constraint_type,
       cc.column_name, r.table_name AS tabela_referenciada
FROM user_constraints c
JOIN user_cons_columns cc ON cc.constraint_name = c.constraint_name
LEFT JOIN user_constraints r ON r.constraint_name = c.r_constraint_name
WHERE c.table_name IN (
    'T_FIN_USUARIO', 'T_FIN_CATEGORIA', 'T_FIN_BANCO', 'T_FIN_DIVIDA_EXT',
    'T_RECEITA', 'T_DESPESA', 'T_FIN_INVESTIMENTO'
)
ORDER BY c.table_name, c.constraint_name, cc.position;

SELECT table_name, column_name, generation_type, identity_options
FROM user_tab_identity_cols
WHERE table_name IN (
    'T_FIN_USUARIO', 'T_FIN_CATEGORIA', 'T_FIN_BANCO', 'T_FIN_DIVIDA_EXT',
    'T_RECEITA', 'T_DESPESA', 'T_FIN_INVESTIMENTO'
)
ORDER BY table_name;

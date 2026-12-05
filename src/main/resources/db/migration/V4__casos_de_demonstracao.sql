-- =====================================================
-- Saga Detective - V4: casos de demonstracao
-- Nao fixa ids: o banco gera e as variaveis guardam cada id (LAST_INSERT_ID).
-- Assim a migracao funciona mesmo que ja existam outros casos cadastrados.
-- O caso 1 veio da V2.
-- =====================================================


-- ---------------- O Roubo do Diamante Estrela ----------------
INSERT INTO caso (titulo, descricao_crime, dificuldade, limite_horas) VALUES
('O Roubo do Diamante Estrela',
 'O Diamante Estrela desapareceu da vitrine principal do Museu Albuquerque durante a madrugada. O vidro estava intacto e nenhum alarme tocou.',
 'FACIL', 8);
SET @c2 = LAST_INSERT_ID();
INSERT INTO suspeito (caso_id, nome, ocupacao, biografia, relacao_vitima) VALUES (@c2, 'Helena Vasquez', 'Curadora do museu', 'Cuida do acervo há 15 anos e foi quem escolheu o diamante para a exposição.', 'Responsável pela peça');
SET @c2_s_helena = LAST_INSERT_ID();
INSERT INTO suspeito (caso_id, nome, ocupacao, biografia, relacao_vitima) VALUES (@c2, 'Rafael Duarte', 'Chefe de segurança', 'Ex-policial. Controla as câmeras, os alarmes e a chave mestra do museu.', 'Responsável pela vigilância');
SET @c2_s_rafael = LAST_INSERT_ID();
INSERT INTO suspeito (caso_id, nome, ocupacao, biografia, relacao_vitima) VALUES (@c2, 'Bruno Lima', 'Restaurador', 'Trabalha sozinho no ateliê do subsolo e quase nunca sobe ao salão.', 'Funcionário do museu');
SET @c2_s_bruno = LAST_INSERT_ID();
INSERT INTO arma (caso_id, nome) VALUES (@c2, 'Chave mestra copiada');
SET @c2_a_chave = LAST_INSERT_ID();
INSERT INTO arma (caso_id, nome) VALUES (@c2, 'Vidro cortado com ferramenta');
SET @c2_a_vidro = LAST_INSERT_ID();
INSERT INTO arma (caso_id, nome) VALUES (@c2, 'Alarme desativado a distância');
SET @c2_a_alarme = LAST_INSERT_ID();
INSERT INTO motivacao (caso_id, descricao) VALUES (@c2, 'Dívidas de jogo');
SET @c2_m_dividas = LAST_INSERT_ID();
INSERT INTO motivacao (caso_id, descricao) VALUES (@c2, 'Vingança contra o museu');
SET @c2_m_vinganca = LAST_INSERT_ID();
INSERT INTO motivacao (caso_id, descricao) VALUES (@c2, 'Encomenda de um colecionador');
SET @c2_m_colecionador = LAST_INSERT_ID();
INSERT INTO solucao_caso (caso_id, suspeito_id, arma_id, motivacao_id) VALUES (@c2, @c2_s_rafael, @c2_a_chave, @c2_m_dividas);
INSERT INTO pista (caso_id, nome, descricao, nivel_revelacao, custo_horas) VALUES (@c2, 'Cópia de chave', 'Uma chaveiraria fez uma cópia recente da chave mestra. O recibo está em nome de R. Duarte.', 1, 1);
SET @c2_p_copia = LAST_INSERT_ID();
INSERT INTO pista (caso_id, nome, descricao, nivel_revelacao, custo_horas) VALUES (@c2, 'Câmera desligada', 'A câmera do corredor foi desligada às 22h10 com o código pessoal do chefe de segurança.', 2, 1);
SET @c2_p_camera = LAST_INSERT_ID();
INSERT INTO pista (caso_id, nome, descricao, nivel_revelacao, custo_horas) VALUES (@c2, 'Extrato de apostas', 'Um extrato mostra dívidas de jogo altas e cobranças atrasadas em nome de Rafael.', 3, 2);
SET @c2_p_extrato = LAST_INSERT_ID();
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c2_s_helena, 'Última vez com o diamante', 'Conferi a vitrine às 21h e estava tudo em ordem. Só o chefe de segurança tem a chave mestra.', NULL, 1);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c2_s_rafael, 'Ronda da noite', 'Fiz a ronda às 22h e não vi nada fora do lugar. A câmera do corredor deve ter falhado sozinha.', @c2_p_camera, 1);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c2_s_rafael, 'Chaves do museu', 'Só eu e a curadora temos acesso. Mas minha chave ficou perdida por alguns dias no mês passado.', @c2_p_copia, 1);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c2_s_bruno, 'Problemas financeiros', 'Eu não tenho dívidas. Quem anda atrás de dinheiro emprestado é o Rafael, ouvi isso nos corredores.', @c2_p_extrato, 2);

-- ---------------- O Último Jantar no Expresso Meridiano ----------------
INSERT INTO caso (titulo, descricao_crime, dificuldade, limite_horas) VALUES
('O Último Jantar no Expresso Meridiano',
 'O empresário Augusto Pires foi encontrado sem vida no vagão-restaurante do Expresso Meridiano, minutos depois do jantar. A janela estava aberta e o trem não parou em nenhuma estação.',
 'MEDIO', 12);
SET @c3 = LAST_INSERT_ID();
INSERT INTO suspeito (caso_id, nome, ocupacao, biografia, relacao_vitima) VALUES (@c3, 'Sofia Menezes', 'Sócia de Augusto', 'Fundou a empresa junto com a vítima e discutia com ele sobre os rumos do negócio.', 'Sócia');
SET @c3_s_sofia = LAST_INSERT_ID();
INSERT INTO suspeito (caso_id, nome, ocupacao, biografia, relacao_vitima) VALUES (@c3, 'Otávio Prado', 'Chef do vagão-restaurante', 'Cozinha no Expresso há 10 anos e prepara os pratos especiais dos passageiros.', 'Fornecedor da empresa de Augusto');
SET @c3_s_otavio = LAST_INSERT_ID();
INSERT INTO suspeito (caso_id, nome, ocupacao, biografia, relacao_vitima) VALUES (@c3, 'Inês Carvalho', 'Secretária de Augusto', 'Cuida da agenda e da correspondência do chefe, e viaja com ele em todas as reuniões.', 'Secretária pessoal');
SET @c3_s_ines = LAST_INSERT_ID();
INSERT INTO arma (caso_id, nome) VALUES (@c3, 'Veneno na sobremesa');
SET @c3_a_veneno = LAST_INSERT_ID();
INSERT INTO arma (caso_id, nome) VALUES (@c3, 'Cordão de seda');
SET @c3_a_cordao = LAST_INSERT_ID();
INSERT INTO arma (caso_id, nome) VALUES (@c3, 'Revólver com silenciador');
SET @c3_a_revolver = LAST_INSERT_ID();
INSERT INTO motivacao (caso_id, descricao) VALUES (@c3, 'Disputa pela empresa');
SET @c3_m_disputa = LAST_INSERT_ID();
INSERT INTO motivacao (caso_id, descricao) VALUES (@c3, 'Segredo descoberto');
SET @c3_m_segredo = LAST_INSERT_ID();
INSERT INTO motivacao (caso_id, descricao) VALUES (@c3, 'Ciúme');
SET @c3_m_ciume = LAST_INSERT_ID();
INSERT INTO solucao_caso (caso_id, suspeito_id, arma_id, motivacao_id) VALUES (@c3, @c3_s_otavio, @c3_a_veneno, @c3_m_segredo);
INSERT INTO pista (caso_id, nome, descricao, nivel_revelacao, custo_horas) VALUES (@c3, 'Frasco vazio', 'Um frasco sem rótulo foi achado na lixeira da cozinha, com resíduo de um alcaloide.', 1, 1);
SET @c3_p_frasco = LAST_INSERT_ID();
INSERT INTO pista (caso_id, nome, descricao, nivel_revelacao, custo_horas) VALUES (@c3, 'Contrato rasgado', 'Pedaços de um contrato mostram que Augusto ia denunciar uma fraude com fornecedores ligada ao chef.', 2, 2);
SET @c3_p_contrato = LAST_INSERT_ID();
INSERT INTO pista (caso_id, nome, descricao, nivel_revelacao, custo_horas) VALUES (@c3, 'Pedido da sobremesa', 'Só Augusto pediu a sobremesa de cereja, preparada em separado pelo chef.', 2, 1);
SET @c3_p_pedido = LAST_INSERT_ID();
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c3_s_sofia, 'Disputa na empresa', 'Brigamos pelos rumos da empresa, mas às 21h30 eu estava no vagão-leito, com várias testemunhas.', NULL, 1);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c3_s_otavio, 'A sobremesa', 'Preparei a sobremesa de cereja como sempre. Ele a pediu separada, só para ele.', @c3_p_pedido, 1);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c3_s_otavio, 'A cozinha', 'Aquele frasco? Era uma essência velha, joguei fora na lixeira da cozinha.', @c3_p_frasco, 2);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c3_s_ines, 'Agenda de Augusto', 'Augusto me pediu para marcar uma reunião com um auditor. Ele estava preocupado com os fornecedores.', @c3_p_contrato, 2);
INSERT INTO depoimento (suspeito_id, topico, texto_resposta, pista_desbloqueada_id, custo_horas) VALUES (@c3_s_ines, 'Álibi', 'Eu cuidava da correspondência dele até as 22h, com a porta do vagão aberta.', NULL, 1);

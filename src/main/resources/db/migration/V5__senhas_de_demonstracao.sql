-- =====================================================
-- Saga Detective - V5: senhas de demonstracao dos usuarios iniciais
-- Os hashes sao BCrypt das senhas documentadas no README.
-- (A V3 nao pode ser editada porque ja foi aplicada: por isso uma nova migracao.)
-- =====================================================

UPDATE usuario
   SET senha = '$2a$10$/ERsh9TxyMtECs1ONDBaquSOYvk0RsDd.87BuJ.ZAmDI0DuazU/VC'
 WHERE email = 'admin@saga.test';

UPDATE usuario
   SET senha = '$2a$10$TSQu4rdiLo3ae0I/i9qRauuolmGCmlnwIlKnTy1wXURsQjn1um5xm'
 WHERE email = 'jogador@saga.test';

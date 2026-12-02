-- Sistema de Gestao de Hotel - DML (dados de teste)
-- As datas usam CURRENT_DATE para que sempre existam reservas futuras e quartos ocupados

INSERT INTO hospede (nome, cpf, telefone, email, data_nascimento) VALUES
('Ana Souza',       '11122233344', '(83) 99911-1111', 'ana@email.com',     '1990-04-12'),
('Bruno Lima',      '22233344455', '(83) 99922-2222', 'bruno@email.com',   '1985-09-30'),
('Carla Mendes',    '33344455566', '(81) 99933-3333', 'carla@email.com',   '1998-01-05'),
('Diego Ferreira',  '44455566677', '(84) 99944-4444', 'diego@email.com',   '1979-07-21'),
('Elisa Rocha',     '55566677788', '(83) 99955-5555', 'elisa@email.com',   '2001-11-02'),
('Fabio Nascimento','66677788899', '(11) 99966-6666', 'fabio@email.com',   '1993-03-18');

INSERT INTO recepcionista (nome, cpf, telefone, turno) VALUES
('Marcos Silva',   '90011122233', '(83) 98811-0001', 'MANHA'),
('Juliana Costa',  '90022233344', '(83) 98822-0002', 'TARDE'),
('Pedro Alves',    '90033344455', '(83) 98833-0003', 'NOITE');

INSERT INTO categoria_quarto (nome, descricao, capacidade, valor_diaria) VALUES
('Standard', 'Quarto simples com cama de casal e ventilador', 2, 150.00),
('Luxo',     'Quarto com ar-condicionado, frigobar e TV',     3, 250.00),
('Suite',    'Suite com varanda, banheira e vista para o mar', 4, 400.00);

INSERT INTO quarto (numero, andar, id_categoria) VALUES
('101', 1, 1),
('102', 1, 1),
('103', 1, 1),
('201', 2, 2),
('202', 2, 2),
('203', 2, 2),
('301', 3, 3),
('302', 3, 3);

INSERT INTO produto (nome, preco) VALUES
('Agua mineral',      5.00),
('Refrigerante lata', 7.00),
('Cerveja long neck', 12.00),
('Chocolate',         8.50),
('Cafe da manha extra', 35.00),
('Lavanderia (peca)', 15.00);

INSERT INTO reserva (id_hospede, id_quarto, id_recepcionista, data_reserva, data_entrada, data_saida, situacao) VALUES
(1, 1, 1, CURRENT_DATE - 30, CURRENT_DATE - 20, CURRENT_DATE - 17, 'CONCLUIDA'),
(2, 3, 2, CURRENT_DATE - 10, CURRENT_DATE - 3,  CURRENT_DATE + 2,  'ATIVA'),
(3, 5, 1, CURRENT_DATE - 5,  CURRENT_DATE - 1,  CURRENT_DATE + 3,  'ATIVA'),
(4, 2, 3, CURRENT_DATE - 2,  CURRENT_DATE + 5,  CURRENT_DATE + 8,  'ATIVA'),
(5, 6, 2, CURRENT_DATE - 1,  CURRENT_DATE + 10, CURRENT_DATE + 14, 'ATIVA'),
(6, 7, 1, CURRENT_DATE - 4,  CURRENT_DATE + 2,  CURRENT_DATE + 4,  'CANCELADA'),
(1, 4, 2, CURRENT_DATE - 15, CURRENT_DATE - 6,  CURRENT_DATE - 4,  'CONCLUIDA'),
(4, 8, 3, CURRENT_DATE - 1,  CURRENT_DATE,      CURRENT_DATE + 3,  'ATIVA');

INSERT INTO hospedagem (id_reserva, id_recepcionista_checkin, id_recepcionista_checkout, data_checkin, data_checkout, valor_diaria) VALUES
(1, 1, 2,    CURRENT_DATE - 20 + TIME '14:00', CURRENT_DATE - 17 + TIME '11:00', 150.00),
(2, 2, NULL, CURRENT_DATE - 3  + TIME '15:30', NULL,                             150.00),
(3, 1, NULL, CURRENT_DATE - 1  + TIME '13:10', NULL,                             250.00),
(7, 2, 3,    CURRENT_DATE - 6  + TIME '16:00', CURRENT_DATE - 4  + TIME '10:30', 250.00);

INSERT INTO consumo (id_hospedagem, id_produto, quantidade, valor_unitario, data_consumo) VALUES
(1, 1, 2, 5.00,  CURRENT_DATE - 19 + TIME '20:00'),
(1, 3, 3, 12.00, CURRENT_DATE - 18 + TIME '21:15'),
(2, 2, 2, 7.00,  CURRENT_DATE - 2  + TIME '18:40'),
(2, 5, 1, 35.00, CURRENT_DATE - 1  + TIME '08:00'),
(2, 6, 4, 15.00, CURRENT_DATE - 1  + TIME '10:00'),
(3, 4, 2, 8.50,  CURRENT_DATE      + TIME '09:30'),
(4, 1, 1, 5.00,  CURRENT_DATE - 5  + TIME '19:00');

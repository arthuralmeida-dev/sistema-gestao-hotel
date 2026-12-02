-- Sistema de Gestao de Hotel - DQL (consultas de teste)

-- 1a. Reservas futuras
SELECT r.id_reserva, h.nome AS hospede, q.numero AS quarto, c.nome AS categoria,
       r.data_entrada, r.data_saida
FROM reserva r
JOIN hospede h ON h.id_hospede = r.id_hospede
JOIN quarto q ON q.id_quarto = r.id_quarto
JOIN categoria_quarto c ON c.id_categoria = q.id_categoria
WHERE r.situacao = 'ATIVA'
  AND r.data_entrada > CURRENT_DATE
ORDER BY r.data_entrada;

-- 1b. Acomodacoes ocupadas no momento
SELECT q.numero AS quarto, c.nome AS categoria, h.nome AS hospede,
       hp.data_checkin, r.data_saida AS saida_prevista
FROM hospedagem hp
JOIN reserva r ON r.id_reserva = hp.id_reserva
JOIN hospede h ON h.id_hospede = r.id_hospede
JOIN quarto q ON q.id_quarto = r.id_quarto
JOIN categoria_quarto c ON c.id_categoria = q.id_categoria
WHERE hp.data_checkout IS NULL
ORDER BY q.numero;

-- 2a. Hospedes cadastrados
SELECT id_hospede, nome, cpf, telefone, email, data_nascimento
FROM hospede
ORDER BY nome;

-- 2b. Recepcionistas
SELECT id_recepcionista, nome, cpf, telefone, turno
FROM recepcionista
ORDER BY nome;

-- 2c. Categorias de quartos com a quantidade de quartos
SELECT c.id_categoria, c.nome, c.descricao, c.capacidade, c.valor_diaria,
       COUNT(q.id_quarto) AS qtd_quartos
FROM categoria_quarto c
LEFT JOIN quarto q ON q.id_categoria = c.id_categoria
GROUP BY c.id_categoria, c.nome, c.descricao, c.capacidade, c.valor_diaria
ORDER BY c.valor_diaria;

-- 3.1. Conta do hospede: periodo e diarias (hospedagem 2)
SELECT hp.id_hospedagem, h.nome AS hospede, q.numero AS quarto,
       hp.data_checkin, hp.data_checkout,
       GREATEST(1, COALESCE(hp.data_checkout, CURRENT_TIMESTAMP)::date - hp.data_checkin::date) AS qtd_diarias,
       hp.valor_diaria,
       GREATEST(1, COALESCE(hp.data_checkout, CURRENT_TIMESTAMP)::date - hp.data_checkin::date) * hp.valor_diaria AS total_diarias
FROM hospedagem hp
JOIN reserva r ON r.id_reserva = hp.id_reserva
JOIN hospede h ON h.id_hospede = r.id_hospede
JOIN quarto q ON q.id_quarto = r.id_quarto
WHERE hp.id_hospedagem = 2;

-- 3.2. Consumos extras lancados (hospedagem 2)
SELECT p.nome AS produto, co.quantidade, co.valor_unitario,
       co.quantidade * co.valor_unitario AS subtotal, co.data_consumo
FROM consumo co
JOIN produto p ON p.id_produto = co.id_produto
WHERE co.id_hospedagem = 2
ORDER BY co.data_consumo;

-- 3.3. Total a pagar (diarias + consumos) (hospedagem 2)
SELECT hp.id_hospedagem,
       GREATEST(1, COALESCE(hp.data_checkout, CURRENT_TIMESTAMP)::date - hp.data_checkin::date) * hp.valor_diaria AS total_diarias,
       COALESCE((SELECT SUM(co.quantidade * co.valor_unitario)
                 FROM consumo co
                 WHERE co.id_hospedagem = hp.id_hospedagem), 0) AS total_consumos,
       GREATEST(1, COALESCE(hp.data_checkout, CURRENT_TIMESTAMP)::date - hp.data_checkin::date) * hp.valor_diaria
       + COALESCE((SELECT SUM(co.quantidade * co.valor_unitario)
                   FROM consumo co
                   WHERE co.id_hospedagem = hp.id_hospedagem), 0) AS total_a_pagar
FROM hospedagem hp
WHERE hp.id_hospedagem = 2;

-- 4. Hospedagens (check-ins) ocorridas no mes atual
SELECT hp.id_hospedagem, h.nome AS hospede, q.numero AS quarto,
       hp.data_checkin, hp.data_checkout, rc.nome AS recepcionista
FROM hospedagem hp
JOIN reserva r ON r.id_reserva = hp.id_reserva
JOIN hospede h ON h.id_hospede = r.id_hospede
JOIN quarto q ON q.id_quarto = r.id_quarto
JOIN recepcionista rc ON rc.id_recepcionista = hp.id_recepcionista_checkin
WHERE EXTRACT(MONTH FROM hp.data_checkin) = EXTRACT(MONTH FROM CURRENT_DATE)
  AND EXTRACT(YEAR FROM hp.data_checkin) = EXTRACT(YEAR FROM CURRENT_DATE)
ORDER BY hp.data_checkin;

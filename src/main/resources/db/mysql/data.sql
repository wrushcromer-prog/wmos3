INSERT IGNORE INTO operators VALUES (1, 'James', 'Carter');
INSERT IGNORE INTO operators VALUES (2, 'Helen', 'Leary');
INSERT IGNORE INTO operators VALUES (3, 'Linda', 'Douglas');
INSERT IGNORE INTO operators VALUES (4, 'Rafael', 'Ortega');
INSERT IGNORE INTO operators VALUES (5, 'Henry', 'Stevens');
INSERT IGNORE INTO operators VALUES (6, 'Sharon', 'Jenkins');

INSERT IGNORE INTO skills VALUES (1, 'forklift');
INSERT IGNORE INTO skills VALUES (2, 'hazmat');
INSERT IGNORE INTO skills VALUES (3, 'cycle count');

INSERT IGNORE INTO operator_skills VALUES (2, 1);
INSERT IGNORE INTO operator_skills VALUES (3, 2);
INSERT IGNORE INTO operator_skills VALUES (3, 3);
INSERT IGNORE INTO operator_skills VALUES (4, 2);
INSERT IGNORE INTO operator_skills VALUES (5, 1);

INSERT IGNORE INTO shipment_types VALUES (1, 'outbound');
INSERT IGNORE INTO shipment_types VALUES (2, 'inbound');
INSERT IGNORE INTO shipment_types VALUES (3, 'return');
INSERT IGNORE INTO shipment_types VALUES (4, 'transfer');
INSERT IGNORE INTO shipment_types VALUES (5, 'replenishment');
INSERT IGNORE INTO shipment_types VALUES (6, 'crossdock');

INSERT IGNORE INTO customers VALUES (1, 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023');
INSERT IGNORE INTO customers VALUES (2, 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749');
INSERT IGNORE INTO customers VALUES (3, 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763');
INSERT IGNORE INTO customers VALUES (4, 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198');
INSERT IGNORE INTO customers VALUES (5, 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765');
INSERT IGNORE INTO customers VALUES (6, 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654');
INSERT IGNORE INTO customers VALUES (7, 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387');
INSERT IGNORE INTO customers VALUES (8, 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683');
INSERT IGNORE INTO customers VALUES (9, 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435');
INSERT IGNORE INTO customers VALUES (10, 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

INSERT IGNORE INTO shipments VALUES (1, 'SO-10001', '2026-07-14', 1, 1);
INSERT IGNORE INTO shipments VALUES (2, 'SO-10002', '2026-07-15', 6, 2);
INSERT IGNORE INTO shipments VALUES (3, 'SO-10003', '2026-07-16', 2, 3);
INSERT IGNORE INTO shipments VALUES (4, 'SO-10004', '2026-07-17', 2, 3);
INSERT IGNORE INTO shipments VALUES (5, 'SO-10005', '2026-07-18', 3, 4);
INSERT IGNORE INTO shipments VALUES (6, 'SO-10006', '2026-07-19', 4, 5);
INSERT IGNORE INTO shipments VALUES (7, 'SO-10007', '2026-07-20', 1, 6);
INSERT IGNORE INTO shipments VALUES (8, 'SO-10008', '2026-07-21', 1, 6);
INSERT IGNORE INTO shipments VALUES (9, 'SO-10009', '2026-07-22', 5, 7);
INSERT IGNORE INTO shipments VALUES (10, 'SO-10010', '2026-07-23', 2, 8);
INSERT IGNORE INTO shipments VALUES (11, 'SO-10011', '2026-07-24', 5, 9);
INSERT IGNORE INTO shipments VALUES (12, 'SO-10012', '2026-07-25', 2, 10);
INSERT IGNORE INTO shipments VALUES (13, 'SO-10013', '2026-07-26', 1, 10);

INSERT IGNORE INTO tasks VALUES (1, 7, '2026-07-28', 'wave released');
INSERT IGNORE INTO tasks VALUES (2, 8, '2026-07-29', 'picked');
INSERT IGNORE INTO tasks VALUES (3, 8, '2026-07-30', 'packed');
INSERT IGNORE INTO tasks VALUES (4, 7, '2026-07-31', 'loaded on trailer');

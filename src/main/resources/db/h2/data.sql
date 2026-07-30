INSERT INTO operators VALUES (default, 'James', 'Carter');
INSERT INTO operators VALUES (default, 'Helen', 'Leary');
INSERT INTO operators VALUES (default, 'Linda', 'Douglas');
INSERT INTO operators VALUES (default, 'Rafael', 'Ortega');
INSERT INTO operators VALUES (default, 'Henry', 'Stevens');
INSERT INTO operators VALUES (default, 'Sharon', 'Jenkins');

INSERT INTO skills VALUES (default, 'forklift');
INSERT INTO skills VALUES (default, 'hazmat');
INSERT INTO skills VALUES (default, 'cycle count');

INSERT INTO operator_skills VALUES (2, 1);
INSERT INTO operator_skills VALUES (3, 2);
INSERT INTO operator_skills VALUES (3, 3);
INSERT INTO operator_skills VALUES (4, 2);
INSERT INTO operator_skills VALUES (5, 1);

INSERT INTO shipment_types VALUES (default, 'outbound');
INSERT INTO shipment_types VALUES (default, 'inbound');
INSERT INTO shipment_types VALUES (default, 'return');
INSERT INTO shipment_types VALUES (default, 'transfer');
INSERT INTO shipment_types VALUES (default, 'replenishment');
INSERT INTO shipment_types VALUES (default, 'crossdock');

INSERT INTO customers VALUES (default, 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023');
INSERT INTO customers VALUES (default, 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749');
INSERT INTO customers VALUES (default, 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763');
INSERT INTO customers VALUES (default, 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198');
INSERT INTO customers VALUES (default, 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765');
INSERT INTO customers VALUES (default, 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654');
INSERT INTO customers VALUES (default, 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387');
INSERT INTO customers VALUES (default, 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683');
INSERT INTO customers VALUES (default, 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435');
INSERT INTO customers VALUES (default, 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

INSERT INTO shipments VALUES (default, 'SO-10001', '2026-07-14', 1, 1);
INSERT INTO shipments VALUES (default, 'SO-10002', '2026-07-15', 6, 2);
INSERT INTO shipments VALUES (default, 'SO-10003', '2026-07-16', 2, 3);
INSERT INTO shipments VALUES (default, 'SO-10004', '2026-07-17', 2, 3);
INSERT INTO shipments VALUES (default, 'SO-10005', '2026-07-18', 3, 4);
INSERT INTO shipments VALUES (default, 'SO-10006', '2026-07-19', 4, 5);
INSERT INTO shipments VALUES (default, 'SO-10007', '2026-07-20', 1, 6);
INSERT INTO shipments VALUES (default, 'SO-10008', '2026-07-21', 1, 6);
INSERT INTO shipments VALUES (default, 'SO-10009', '2026-07-22', 5, 7);
INSERT INTO shipments VALUES (default, 'SO-10010', '2026-07-23', 2, 8);
INSERT INTO shipments VALUES (default, 'SO-10011', '2026-07-24', 5, 9);
INSERT INTO shipments VALUES (default, 'SO-10012', '2026-07-25', 2, 10);
INSERT INTO shipments VALUES (default, 'SO-10013', '2026-07-26', 1, 10);

INSERT INTO tasks VALUES (default, 7, '2026-07-28', 'wave released');
INSERT INTO tasks VALUES (default, 8, '2026-07-29', 'picked');
INSERT INTO tasks VALUES (default, 8, '2026-07-30', 'packed');
INSERT INTO tasks VALUES (default, 7, '2026-07-31', 'loaded on trailer');

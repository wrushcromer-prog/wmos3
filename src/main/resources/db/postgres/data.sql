INSERT INTO operators (first_name, last_name) SELECT 'James', 'Carter' WHERE NOT EXISTS (SELECT * FROM operators WHERE id=1);
INSERT INTO operators (first_name, last_name) SELECT 'Helen', 'Leary' WHERE NOT EXISTS (SELECT * FROM operators WHERE id=2);
INSERT INTO operators (first_name, last_name) SELECT 'Linda', 'Douglas' WHERE NOT EXISTS (SELECT * FROM operators WHERE id=3);
INSERT INTO operators (first_name, last_name) SELECT 'Rafael', 'Ortega' WHERE NOT EXISTS (SELECT * FROM operators WHERE id=4);
INSERT INTO operators (first_name, last_name) SELECT 'Henry', 'Stevens' WHERE NOT EXISTS (SELECT * FROM operators WHERE id=5);
INSERT INTO operators (first_name, last_name) SELECT 'Sharon', 'Jenkins' WHERE NOT EXISTS (SELECT * FROM operators WHERE id=6);

INSERT INTO skills (name) SELECT 'forklift' WHERE NOT EXISTS (SELECT * FROM skills WHERE name='forklift');
INSERT INTO skills (name) SELECT 'hazmat' WHERE NOT EXISTS (SELECT * FROM skills WHERE name='hazmat'); 
INSERT INTO skills (name) SELECT 'cycle count' WHERE NOT EXISTS (SELECT * FROM skills WHERE name='cycle count');

INSERT INTO operator_skills VALUES (2, 1) ON CONFLICT (operator_id, skill_id) DO NOTHING;
INSERT INTO operator_skills VALUES (3, 2) ON CONFLICT (operator_id, skill_id) DO NOTHING;
INSERT INTO operator_skills VALUES (3, 3) ON CONFLICT (operator_id, skill_id) DO NOTHING;
INSERT INTO operator_skills VALUES (4, 2) ON CONFLICT (operator_id, skill_id) DO NOTHING;
INSERT INTO operator_skills VALUES (5, 1) ON CONFLICT (operator_id, skill_id) DO NOTHING;

INSERT INTO shipment_types (name) SELECT 'outbound' WHERE NOT EXISTS (SELECT * FROM shipment_types WHERE name='outbound');
INSERT INTO shipment_types (name) SELECT 'inbound' WHERE NOT EXISTS (SELECT * FROM shipment_types WHERE name='inbound');
INSERT INTO shipment_types (name) SELECT 'return' WHERE NOT EXISTS (SELECT * FROM shipment_types WHERE name='return');
INSERT INTO shipment_types (name) SELECT 'transfer' WHERE NOT EXISTS (SELECT * FROM shipment_types WHERE name='transfer');
INSERT INTO shipment_types (name) SELECT 'replenishment' WHERE NOT EXISTS (SELECT * FROM shipment_types WHERE name='replenishment');
INSERT INTO shipment_types (name) SELECT 'crossdock' WHERE NOT EXISTS (SELECT * FROM shipment_types WHERE name='crossdock');

INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=1);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=2);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=3);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=4);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=5);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=6);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=7);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=8);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=9);
INSERT INTO customers (first_name, last_name, address, city, telephone) SELECT 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487' WHERE NOT EXISTS (SELECT * FROM customers WHERE id=10);

INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10001', '2026-07-14', 1, 1 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=1);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10002', '2026-07-15', 6, 2 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=2);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10003', '2026-07-16', 2, 3 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=3);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10004', '2026-07-17', 2, 3 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=4);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10005', '2026-07-18', 3, 4 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=5);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10006', '2026-07-19', 4, 5 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=6);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10007', '2026-07-20', 1, 6 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=7);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10008', '2026-07-21', 1, 6 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=8);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10009', '2026-07-22', 5, 7 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=9);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10010', '2026-07-23', 2, 8 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=10);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10011', '2026-07-24', 5, 9 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=11);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10012', '2026-07-25', 2, 10 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=12);
INSERT INTO shipments (name, ship_date, type_id, customer_id) SELECT 'SO-10013', '2026-07-26', 1, 10 WHERE NOT EXISTS (SELECT * FROM shipments WHERE id=13);

INSERT INTO tasks (shipment_id, task_date, description) SELECT 7, '2026-07-28', 'wave released' WHERE NOT EXISTS (SELECT * FROM tasks WHERE id=1);
INSERT INTO tasks (shipment_id, task_date, description) SELECT 8, '2026-07-29', 'picked' WHERE NOT EXISTS (SELECT * FROM tasks WHERE id=2);
INSERT INTO tasks (shipment_id, task_date, description) SELECT 8, '2026-07-30', 'packed' WHERE NOT EXISTS (SELECT * FROM tasks WHERE id=3);
INSERT INTO tasks (shipment_id, task_date, description) SELECT 7, '2026-07-31', 'loaded on trailer' WHERE NOT EXISTS (SELECT * FROM tasks WHERE id=4);

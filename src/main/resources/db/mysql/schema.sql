CREATE TABLE IF NOT EXISTS operators (
  id INT(4) UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  first_name VARCHAR(30),
  last_name VARCHAR(30),
  INDEX(last_name)
) engine=InnoDB;

CREATE TABLE IF NOT EXISTS skills (
  id INT(4) UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80),
  INDEX(name)
) engine=InnoDB;

CREATE TABLE IF NOT EXISTS operator_skills (
  operator_id INT(4) UNSIGNED NOT NULL,
  skill_id INT(4) UNSIGNED NOT NULL,
  FOREIGN KEY (operator_id) REFERENCES operators(id),
  FOREIGN KEY (skill_id) REFERENCES skills(id),
  UNIQUE (operator_id,skill_id)
) engine=InnoDB;

CREATE TABLE IF NOT EXISTS shipment_types (
  id INT(4) UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80),
  INDEX(name)
) engine=InnoDB;

CREATE TABLE IF NOT EXISTS customers (
  id INT(4) UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  first_name VARCHAR(30),
  last_name VARCHAR(30),
  address VARCHAR(255),
  city VARCHAR(80),
  telephone VARCHAR(20),
  INDEX(last_name)
) engine=InnoDB;

CREATE TABLE IF NOT EXISTS shipments (
  id INT(4) UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(30),
  ship_date DATE,
  type_id INT(4) UNSIGNED NOT NULL,
  customer_id INT(4) UNSIGNED,
  INDEX(name),
  FOREIGN KEY (customer_id) REFERENCES customers(id),
  FOREIGN KEY (type_id) REFERENCES shipment_types(id),
  UNIQUE (customer_id, name)
) engine=InnoDB;

CREATE TABLE IF NOT EXISTS tasks (
  id INT(4) UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  shipment_id INT(4) UNSIGNED,
  task_date DATE,
  description VARCHAR(255),
  FOREIGN KEY (shipment_id) REFERENCES shipments(id)
) engine=InnoDB;

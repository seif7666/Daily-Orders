INSERT INTO restaurant (id,name, phone,another_phone) VALUES (100,'Rest1','010000', '');
INSERT INTO restaurant (id,name, phone,another_phone) VALUES (101,'Rest2','01545400', '');

insert into restaurant_order (created_by_id,restaurant_id,status,orderid) values (NULL,100,'OPENED',100);
insert into restaurant_order (created_by_id,restaurant_id,status,orderid) values (NULL,101,'OPENED',200);


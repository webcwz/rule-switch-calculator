-- // 写法1
-- SELECT
-- u.name,
-- o.user_id AS user_id,
-- o.product as product_name,
-- MAX(o.amount) as product_amount,
-- o.created_at as order_date
-- FROM users u
-- JOIN orders o ON u.id = o.user_id
-- GROUP BY u.name, o.user_id, o.product, o.created_at

-- // 写法2
-- SELECT
--     u.name,
--     o.user_id AS user_id,
--     o.product as product_name,
--     o.amount as product_amount,
--     o.created_at as order_date
-- FROM users u
-- JOIN orders o ON u.id = o.user_id
-- ORDER BY o.amount DESC LIMIT 1;


SELECT
    user_id,
    COUNT(*) AS 订单数量
FROM orders
GROUP BY user_id;
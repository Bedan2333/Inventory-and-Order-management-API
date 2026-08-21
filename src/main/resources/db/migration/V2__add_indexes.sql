-- V2: Add indexes for common query patterns

-- Speed up product name search and active filtering
CREATE INDEX IF NOT EXISTS idx_product_active ON product (active);
CREATE INDEX IF NOT EXISTS idx_product_name   ON product (name);

-- Speed up order lookups by status and customer
CREATE INDEX IF NOT EXISTS idx_order_status      ON orders (status);
CREATE INDEX IF NOT EXISTS idx_order_customer_id ON orders (customer_id);

-- Speed up order item lookups
CREATE INDEX IF NOT EXISTS idx_order_item_order_id   ON order_item (order_id);
CREATE INDEX IF NOT EXISTS idx_order_item_product_id ON order_item (product_id);

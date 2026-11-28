CREATE TABLE ORDER_STATUS_HISTORY( -- id, order_id, old_status, new_status, changed_at
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    old_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_order_status_history_order_id ON ORDER_STATUS_HISTORY(order_id);
CREATE INDEX idx_orders_created_at ON ORDERS(created_at);
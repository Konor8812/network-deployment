CREATE TABLE devices (
                         id BIGSERIAL PRIMARY KEY,

                         type VARCHAR(50) NOT NULL,

                         mac_address VARCHAR(255) NOT NULL,

                         uplink_id BIGINT,

                         CONSTRAINT uk_devices_mac_address UNIQUE (mac_address),

                         CONSTRAINT fk_devices_uplink
                             FOREIGN KEY (uplink_id)
                                 REFERENCES devices (id)
                                 ON DELETE SET NULL
);

CREATE INDEX idx_devices_uplink_id ON devices (uplink_id);

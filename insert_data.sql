-- ROOT 1
INSERT INTO devices (id, type, mac_address, uplink_id) VALUES
                                                           (100, 'GATEWAY', 'AA:01', NULL),
                                                           (101, 'SWITCH',  'AA:02', 100),
                                                           (102, 'SWITCH',  'AA:03', 100),
                                                           (103, 'ACCESS_POINT', 'AA:04', 101),
                                                           (104, 'ACCESS_POINT', 'AA:05', 101),
                                                           (105, 'ACCESS_POINT', 'AA:06', 102);

-- ROOT 2
INSERT INTO devices (id, type, mac_address, uplink_id) VALUES
                                                           (200, 'GATEWAY', 'BB:01', NULL),
                                                           (201, 'SWITCH',  'BB:02', 200),
                                                           (202, 'ACCESS_POINT', 'BB:03', 201),
                                                           (203, 'ACCESS_POINT', 'BB:04', 201);

-- ROOT 3
INSERT INTO devices (id, type, mac_address, uplink_id) VALUES
                                                           (300, 'SWITCH', 'CC:01', NULL),
                                                           (301, 'SWITCH', 'CC:02', 300),
                                                           (302, 'SWITCH', 'CC:03', 300),
                                                           (303, 'ACCESS_POINT', 'CC:04', 301),
                                                           (304, 'ACCESS_POINT', 'CC:05', 302),
                                                           (305, 'ACCESS_POINT', 'CC:06', 302);

-- ROOT 4
INSERT INTO devices (id, type, mac_address, uplink_id) VALUES
                                                           (400, 'GATEWAY', 'DD:01', NULL),
                                                           (401, 'SWITCH',  'DD:02', 400),
                                                           (402, 'SWITCH',  'DD:03', 401),
                                                           (403, 'ACCESS_POINT', 'DD:04', 402),
                                                           (404, 'ACCESS_POINT', 'DD:05', 402);

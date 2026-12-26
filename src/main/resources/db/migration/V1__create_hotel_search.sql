CREATE TABLE hotel_search (
    search_id    VARCHAR2(36)  PRIMARY KEY,
    hotel_id     VARCHAR2(64 CHAR)  NOT NULL,
    check_in     DATE          NOT NULL,
    check_out    DATE          NOT NULL,
    ages         VARCHAR2(512) NOT NULL,
    created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL
);

CREATE INDEX idx_hotel_search_identity ON hotel_search (hotel_id, check_in, check_out, ages);

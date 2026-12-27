CREATE TABLE carriers (
                          id          BIGSERIAL PRIMARY KEY,
                          name        VARCHAR(100) NOT NULL,
                          code        VARCHAR(20)  NOT NULL UNIQUE,
                          active      BOOLEAN      NOT NULL DEFAULT TRUE,
                          created_at  TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE rate_rules (
                            id                 BIGSERIAL PRIMARY KEY,
                            carrier_id         BIGINT         NOT NULL REFERENCES carriers(id),
                            origin             VARCHAR(50)    NOT NULL,
                            destination        VARCHAR(50)    NOT NULL,
                            mode               VARCHAR(20)    NOT NULL,
                            min_weight         NUMERIC(10, 2) NOT NULL CHECK (min_weight >= 0),
                            max_weight         NUMERIC(10, 2) NOT NULL CHECK (max_weight >= min_weight),
                            base_rate          NUMERIC(12, 2) NOT NULL CHECK (base_rate > 0),
                            fuel_surcharge_pct NUMERIC(5, 2)  NOT NULL DEFAULT 0.00 CHECK (fuel_surcharge_pct >= 0),
                            effective_from     DATE           NOT NULL,
                            effective_to       DATE           NOT NULL CHECK (effective_to >= effective_from)
);

CREATE INDEX idx_rate_rules_route_mode ON rate_rules (origin, destination, mode);

CREATE TABLE quote_history (
                               id                  BIGSERIAL PRIMARY KEY,
                               origin              VARCHAR(50)    NOT NULL,
                               destination         VARCHAR(50)    NOT NULL,
                               weight              NUMERIC(10, 2) NOT NULL CHECK (weight > 0),
                               selected_carrier_id BIGINT         NOT NULL REFERENCES carriers(id),
                               total_cost          NUMERIC(12, 2) NOT NULL CHECK (total_cost > 0),
                               calculated_at       TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
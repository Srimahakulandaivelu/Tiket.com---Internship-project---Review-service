CREATE SEQUENCE review_id_seq START 1;

CREATE TABLE reviews(
    review_id VARCHAR(20) PRIMARY KEY DEFAULT ('R' || LPAD(nextval('review_id_seq')::TEXT, 3, '0')),
    user_id VARCHAR(10) NOT NULL,
    variant_id VARCHAR(10) NOT NULL,
    merchant_id VARCHAR(10) NOT NULL,
    rating INTEGER NOT NULL ,
    review_text TEXT,
    status VARCHAR(30) NOT NULL  DEFAULT('active'),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT check_review_rating CHECK(rating BETWEEN 1 AND 5),
    CONSTRAINT check_review_status CHECK(status IN ('active', 'flagged', 'removed')),
    CONSTRAINT unique_review_user_variant_merchant UNIQUE(user_id, variant_id, merchant_id)
);

CREATE INDEX idx_reviews_variant_merchant ON reviews (variant_id, merchant_id);
CREATE INDEX idx_reviews_user_id ON reviews (user_id);
CREATE EXTENSION IF NOT EXISTS pgcrypto;

insert into	 public.court (name,description, created_at,   updated_at)
SELECT
	'Court'||gs,
	'Description for court ' || gs || ': ' || encode(gen_random_bytes(20), 'hex'),
	now() - (random() * interval '365 days'),
	now() - (random() * interval '30 days')
FROM generate_series(1,10000000) gs;
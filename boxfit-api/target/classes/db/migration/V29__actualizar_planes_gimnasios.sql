UPDATE gimnasios SET plan = 'BASICO' WHERE plan IN ('FREE', 'STARTER');
UPDATE gimnasios SET plan = 'PREMIUM' WHERE plan = 'ENTERPRISE';
UPDATE gimnasios SET limite_miembros = 50 WHERE plan = 'BASICO';
UPDATE gimnasios SET limite_miembros = 200 WHERE plan = 'PRO';
UPDATE gimnasios SET limite_miembros = 999999 WHERE plan = 'PREMIUM';
UPDATE gimnasios SET fecha_trial_expiracion = CURRENT_DATE + 14 WHERE fecha_trial_expiracion IS NULL;

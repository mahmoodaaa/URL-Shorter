-- Quick Fix: Update existing user to ADMIN role
-- Replace 'mah@gmail.com' with your actual email

UPDATE users 
SET role = 'ADMIN' 
WHERE email = 'mah@gmail.com';

-- Verify the change
SELECT id, full_name, email, role, is_active 
FROM users 
WHERE email = 'mah@gmail.com';


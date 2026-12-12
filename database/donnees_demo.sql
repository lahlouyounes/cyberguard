USE cyberguard;
-- Comptes de démonstration (à changer en dehors d'une démo)
INSERT INTO utilisateur (nom, email, mot_de_passe, role) VALUES
('Administrateur', 'admin@cyberguard.local', '120000:XBZ9pelmN8wb4JWivXU9Dg==:wVGgy/+V/DDi+93hFVmZfcsmMEJmHh9FR1ersoQSAlY=', 'ADMIN'),
('Karim Technicien', 'tech@cyberguard.local', '120000:FucxspogQhXAkcOTwKlHRQ==:b1lCNGiDtYmCnI+ZzTvJFdcgEGI7PcNmlcCzAuTT9Fs=', 'TECHNICIEN'),
('Sara Utilisatrice', 'user@cyberguard.local', '120000:ebs5o2FOZDgMzbMDMox2qg==:aR/qLKcL/NHSLxk65WJV9U9CanGQiQ7erBCf4lTfMec=', 'USER');

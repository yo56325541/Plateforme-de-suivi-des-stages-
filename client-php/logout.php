<?php
declare(strict_types=1);
require_once __DIR__ . '/commun.php';

// Rien à faire côté serveur : l'API ne garde aucune session. Il suffit d'oublier le jeton.
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    garderJeton('', 1);
}
aller('index.php');

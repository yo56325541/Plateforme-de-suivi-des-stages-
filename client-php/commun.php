<?php
declare(strict_types=1);
require_once __DIR__ . '/ApiClient.php';

const COOKIE = 'jwt';

/** Le cookie est illisible en JavaScript (httponly) et n'est jamais envoyé depuis un autre site (samesite). */
function garderJeton(string $jeton, int $expiration): void
{
    setcookie(COOKIE, $jeton, ['expires' => $expiration, 'path' => '/', 'httponly' => true, 'samesite' => 'Strict']);
}

function clientConnecte(): ApiClient
{
    if (empty($_COOKIE[COOKIE])) {
        aller('index.php');
    }
    return new ApiClient($_COOKIE[COOKIE]);
}

function aller(string $page): never
{
    header('Location: ' . $page);
    exit;
}

/** Un jeton refusé renvoie à la connexion ; les autres erreurs sont affichées dans la page. */
function messageErreur(RuntimeException $erreur): string
{
    if ($erreur->getCode() === 401) {
        garderJeton('', 1);
        aller('index.php?expire=1');
    }
    return $erreur->getMessage();
}

function h(mixed $texte): string
{
    return htmlspecialchars((string) $texte, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function entete(string $titre, bool $connecte = true): void
{
    ?><!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><?= h($titre) ?> · StageTrack (client PHP)</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
<header>
    <strong>StageTrack</strong> <span>Client PHP de l'API</span>
    <?php if ($connecte): ?><form action="logout.php" method="post"><button class="clair">Déconnexion</button></form><?php endif ?>
</header>
<main>
    <h1><?= h($titre) ?></h1>
<?php
}

function pied(): void
{
    echo "</main>\n</body>\n</html>\n";
}

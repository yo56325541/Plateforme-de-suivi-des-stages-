<?php
declare(strict_types=1);
require_once __DIR__ . '/commun.php';

$erreur = isset($_GET['expire']) ? 'Votre jeton a expiré. Reconnectez-vous.' : null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    try {
        $jeton = (new ApiClient())->authenticate((string) ($_POST['username'] ?? ''), (string) ($_POST['password'] ?? ''));
        garderJeton($jeton, time() + 3600);
        aller('list.php');
    } catch (RuntimeException $ex) {
        $erreur = $ex->getMessage();
    }
} elseif (!empty($_COOKIE[COOKIE]) && $erreur === null) {
    aller('list.php');
}

entete('Connexion', false);
?>
<form method="post" class="carte">
    <?php if ($erreur): ?><p class="erreur" role="alert"><?= h($erreur) ?></p><?php endif ?>
    <label>Identifiant<input name="username" autocomplete="username" required autofocus value="<?= h($_POST['username'] ?? '') ?>"></label>
    <label>Mot de passe<input name="password" type="password" autocomplete="current-password" required></label>
    <button>Se connecter</button>
</form>
<?php pied();

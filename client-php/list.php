<?php
declare(strict_types=1);
require_once __DIR__ . '/commun.php';

$client = clientConnecte();
$erreur = $_GET['erreur'] ?? null;
try {
    $tableau = $client->get('/api/tableau');
} catch (RuntimeException $ex) {
    entete('Entreprises');
    echo '<p class="erreur" role="alert">' . h(messageErreur($ex)) . '</p>';
    pied();
    exit;
}
$profil = $tableau['profil'];
$admin = $profil['role'] === 'ADMIN';

entete('Bonjour ' . $profil['nomComplet']);
?>
<p>Rôle : <?= h($profil['roleLibelle']) ?></p>
<?php if ($erreur): ?><p class="erreur" role="alert"><?= h($erreur) ?></p><?php endif ?>

<h2>Stages</h2>
<table>
    <thead><tr><th>Étudiant</th><th>Sujet</th><th>Entreprise</th><th>Statut</th></tr></thead>
    <tbody>
    <?php foreach ($tableau['stages'] as $stage): ?>
        <tr><td><?= h($stage['etudiant']) ?></td><td><?= h($stage['sujet']) ?></td><td><?= h($stage['entreprise']) ?></td><td><?= h($stage['statutLibelle']) ?></td></tr>
    <?php endforeach ?>
    <?php if (!$tableau['stages']): ?><tr><td colspan="4">Aucun stage.</td></tr><?php endif ?>
    </tbody>
</table>

<?php if ($admin): ?>
<div class="ligne"><h2>Entreprises</h2><a class="bouton" href="edit.php">Ajouter</a></div>
<table>
    <thead><tr><th>Nom</th><th>Secteur</th><th>Ville</th><th>Actions</th></tr></thead>
    <tbody>
    <?php foreach ($tableau['entreprises'] as $entreprise): ?>
        <tr>
            <td><?= h($entreprise['nom']) ?></td><td><?= h($entreprise['secteur']) ?></td><td><?= h($entreprise['ville']) ?></td>
            <td class="actions">
                <a href="edit.php?id=<?= (int) $entreprise['id'] ?>">Modifier</a>
                <form action="delete.php" method="post" onsubmit="return confirm('Supprimer cette entreprise ?')">
                    <input type="hidden" name="id" value="<?= (int) $entreprise['id'] ?>">
                    <button class="danger">Supprimer</button>
                </form>
            </td>
        </tr>
    <?php endforeach ?>
    </tbody>
</table>
<?php endif;
pied();

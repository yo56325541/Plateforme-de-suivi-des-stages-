<?php
declare(strict_types=1);
require_once __DIR__ . '/commun.php';

const CHAMPS = ['nom' => 'Nom', 'secteur' => 'Secteur', 'adresse' => 'Adresse', 'ville' => 'Ville',
    'telephone' => 'Téléphone', 'email' => 'E-mail', 'nomTuteur' => 'Tuteur'];
const OBLIGATOIRES = ['nom', 'secteur', 'adresse', 'ville'];

$client = clientConnecte();
$id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT) ?: null;
$valeurs = [];
$erreur = null;

try {
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        foreach (CHAMPS as $nom => $libelle) {
            $valeurs[$nom] = trim((string) ($_POST[$nom] ?? ''));
        }
        $id ? $client->put("/api/entreprises/$id", $valeurs) : $client->post('/api/entreprises', $valeurs);
        aller('list.php');
    }
    if ($id) {
        $trouvees = array_filter($client->get('/api/tableau')['entreprises'], fn($entreprise) => $entreprise['id'] === $id);
        $valeurs = reset($trouvees) ?: aller('list.php');
    }
} catch (RuntimeException $ex) {
    $erreur = messageErreur($ex);
}

entete($id ? "Modifier l'entreprise" : 'Nouvelle entreprise');
?>
<form method="post" class="carte">
    <?php if ($erreur): ?><p class="erreur" role="alert"><?= h($erreur) ?></p><?php endif ?>
    <?php foreach (CHAMPS as $nom => $libelle): ?>
        <label><?= h($libelle) ?><input name="<?= $nom ?>" value="<?= h($valeurs[$nom] ?? '') ?>"<?= in_array($nom, OBLIGATOIRES, true) ? ' required' : '' ?>></label>
    <?php endforeach ?>
    <button>Enregistrer</button> <a href="list.php">Annuler</a>
</form>
<?php pied();

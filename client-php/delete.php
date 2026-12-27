<?php
declare(strict_types=1);
require_once __DIR__ . '/commun.php';

$id = filter_input(INPUT_POST, 'id', FILTER_VALIDATE_INT);
if ($_SERVER['REQUEST_METHOD'] === 'POST' && $id) {
    try {
        clientConnecte()->delete("/api/entreprises/$id");
    } catch (RuntimeException $ex) {
        aller('list.php?erreur=' . rawurlencode(messageErreur($ex)));
    }
}
aller('list.php');

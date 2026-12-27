<?php
declare(strict_types=1);

/** Appelle l'API REST de StageTrack avec un jeton JWT. */
class ApiClient
{
    private string $baseUrl;

    public function __construct(private ?string $token = null)
    {
        $this->baseUrl = getenv('API_URL') ?: 'http://localhost:8080';
    }

    /** Échange l'identifiant et le mot de passe contre un jeton. */
    public function authenticate(string $username, string $password): string
    {
        $corps = http_build_query(['username' => $username, 'password' => $password]);
        return $this->token = $this->envoyer('POST', '/auth/login', $corps, 'application/x-www-form-urlencoded');
    }

    public function get(string $chemin): array
    {
        return json_decode($this->envoyer('GET', $chemin), true);
    }

    public function post(string $chemin, array $donnees): void
    {
        $this->envoyer('POST', $chemin, json_encode($donnees, JSON_INVALID_UTF8_SUBSTITUTE), 'application/json');
    }

    public function put(string $chemin, array $donnees): void
    {
        $this->envoyer('PUT', $chemin, json_encode($donnees, JSON_INVALID_UTF8_SUBSTITUTE), 'application/json');
    }

    public function delete(string $chemin): void
    {
        $this->envoyer('DELETE', $chemin);
    }

    private function envoyer(string $methode, string $chemin, ?string $corps = null, ?string $type = null): string
    {
        $entetes = ['Accept: application/json, text/plain'];
        if ($type !== null) {
            $entetes[] = 'Content-Type: ' . $type;
        }
        if ($this->token !== null) {
            $entetes[] = 'Authorization: Bearer ' . $this->token;
        }
        $ch = curl_init($this->baseUrl . $chemin);
        curl_setopt_array($ch, [
            CURLOPT_CUSTOMREQUEST => $methode,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HTTPHEADER => $entetes,
            CURLOPT_CONNECTTIMEOUT => 5,
            CURLOPT_TIMEOUT => 20,
        ]);
        if ($corps !== null) {
            curl_setopt($ch, CURLOPT_POSTFIELDS, $corps);
        }
        $reponse = curl_exec($ch);
        $code = curl_getinfo($ch, CURLINFO_HTTP_CODE);

        if ($reponse === false) {
            throw new RuntimeException("L'application Spring Boot ne répond pas. Vérifiez qu'elle est démarrée.");
        }
        if ($code >= 200 && $code < 300) {
            return $reponse;
        }
        $erreur = json_decode($reponse, true);
        $message = match (true) {
            is_array($erreur) && !empty($erreur['champs']) => implode(' ', $erreur['champs']),
            $code === 403 => "Votre rôle ne permet pas cette action.",
            is_array($erreur) && !empty($erreur['message']) => $erreur['message'],
            $chemin === '/auth/login' && $code === 401 => 'Identifiant ou mot de passe incorrect.',
            $code === 401 => 'Votre jeton a expiré. Reconnectez-vous.',
            default => "L'appel a échoué (code $code).",
        };
        throw new RuntimeException($message, $code);
    }
}

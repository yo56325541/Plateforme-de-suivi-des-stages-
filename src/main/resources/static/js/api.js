// Appels à l'API REST avec un jeton JWT (en-tête « Authorization: Bearer ... »).
// Le jeton reste en mémoire : il n'est écrit ni dans un cookie, ni dans le stockage du navigateur.
window.appelApi = (() => {
    let jeton = null;

    async function demanderJeton() {
        const reponse = await fetch("/auth/jeton");
        if (!reponse.ok) throw new Error("Votre session a expiré. Rechargez la page.");
        return reponse.text();
    }

    async function envoyer(url, options) {
        jeton ??= demanderJeton().catch((erreur) => { jeton = null; throw erreur; });
        const headers = { Accept: "application/json", ...options.headers, Authorization: "Bearer " + await jeton };
        return fetch(url, { ...options, headers, credentials: "omit" });
    }

    return async (url, options = {}) => {
        const reponse = await envoyer(url, options);
        if (reponse.status !== 401) return reponse;
        // Jeton expiré : on en demande un nouveau, une seule fois.
        jeton = null;
        return envoyer(url, options);
    };
})();

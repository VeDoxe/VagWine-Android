# VagWine — expérimentation USB Lab 1 (19 décembre 2026)

Base : TRESPSSR/VagWine-Android v0.2.0, commit
`3ab9c1d6c27bf8f68632baee803574b703013b53`.
Projet indépendant, non officiel. Les licences MIT/GPLv3 et mentions de tiers
d'origine restent incluses. Aucun logiciel VCDS ni firmware d'adaptateur fourni.
Utiliser uniquement un logiciel et une interface que vous êtes autorisé à utiliser.

## Modifications
- Le voyant USB devient vert seulement lorsqu'une passerelle USB a démarré.
  Cela ne prouve pas une communication avec un calculateur.
- Si une connexion sélectionnée disparaît, toutes les passerelles de la
  session sont arrêtées, le voyant devient rouge et une alerte demande de
  terminer puis relancer la session. Pas de reconnexion automatique.
- Un périphérique USB sans rapport ne fait pas redémarrer les passerelles.
- Le test système distingue le HID simulé du périphérique physique et ne
  valide plus l'étape 6 si aucun câble reconnu n'est réellement ouvert.
- Les logs du test système indiquent le modèle du téléphone, version/API
  Android et ABI. L'étape 6 ne valide pas les échanges avec un calculateur.

## Construction de l'APK via GitHub
1. Créer un fork de https://github.com/TRESPSSR/VagWine-Android.
2. Sur un PC doté de Git, cloner votre fork, puis créer une branche dédiée.
   Le fichier patch livré séparément doit être dans le répertoire courant.
   Exécuter depuis la racine du clone :

   ```bash
   git switch -c usb-lab-1 3ab9c1d6c27bf8f68632baee803574b703013b53
   git apply --check /chemin/vers/vagwine-usb-lab-1.patch
   git apply /chemin/vers/vagwine-usb-lab-1.patch
   git add .
   git commit -m "USB Lab 1: guard session and validate physical bridge"
   git push -u origin usb-lab-1
   ```

3. Sur votre fork GitHub, activer Actions si désactivé. Ouvrir le workflow
   `android-apk`, cliquer Run workflow, choisir la branche usb-lab-1 et
   laisser build_full désactivé pour le premier test.
4. Si le workflow n'est pas activable, ouvrir une PR de la branche vers
   main **dans votre fork** (pas dans le dépôt d'origine).
5. Après succès des étapes Test/Lint/Build et validation des bibliothèques,
   télécharger l'artefact `vagwine-lean-debug-apk` puis extraire l'APK.
   Le runtime Wine sera téléchargé une première fois par l'application.
   Pour une version complètement hors ligne, relancer le workflow avec
   build_full activé.

Le code est aussi livré dans une archive complète. Ne pas utiliser la
signature de débogage publique pour une diffusion générale. L'identifiant
d'application est volontairement inchangé (dépendances natives X11).
Une APK de test signée avec une autre clé ne peut pas remplacer l'APK
officielle : exporter les données avant toute désinstallation. Ne pas
désinstaller sans sauvegarde. Désactiver les vérifications automatiques
de mise à jour dans la version de test pour éviter la confusion avec
les versions officielles.

## Première validation : Samsung One UI 9 / Android 17, câble HEX-V2
La prise en charge d'Android 17 n'est pas encore confirmée.

1. Tester d'abord l'APK officielle v0.2.0 du dépôt, puis la version Lab.
2. Installer le runtime. Vérifier le lancement sans câble et l'affichage X11.
3. Brancher seulement le câble USB via OTG, sans véhicule. Autoriser l'accès
   USB et noter le VID:PID affiché. Ouvrir Logs > System check.
4. Exporter le journal : relever les six étapes du test, le VID:PID et les
   éventuelles erreurs USB, Wine ou X11. L'étape 6 peut échouer si le câble
   requiert une alimentation externe ou ne correspond pas au pilote.
5. Avec le câble branché au téléphone mais pas au véhicule, lancer une
   session. Vérifier que le voyant n'annonce pas une passerelle active si
   le démarrage échoue. Débrancher et rebrancher à l'arrêt, sans opération
   véhicule. Une perte de connexion doit laisser un voyant rouge et imposer
   une nouvelle session. Tester également une session hors ligne.
6. Seulement après validation sur banc / matériel compatible, faire des
   essais de lecture sur un véhicule immobilisé. Pas de codage, adaptation,
   effacement de défauts, test actionneur, programmation ni mise à jour
   de firmware avec cette version expérimentale.

Avant de partager un journal, retirer les données personnelles, VIN,
numéros de série, jetons et chemins sensibles.

## Niveau de validation
- 13 tests JUnit de logique pure ont réussi dans l'environnement de travail.
- Compilation complète Android / lint / tests instrumentés : pas effectués
  (SDK et NDK Android absents).
- Pas de test physique ni de garantie de compatibilité Android 17/One UI 9.
- La reconnexion automatique a volontairement été retirée ; relancer
  la session est nécessaire après une perte de câble.

## USB Lab 2 : importer une installation Windows existante
- Copier le dossier qui contient VCDS.exe depuis le PC vers un sous-dossier
  dédié (par exemple Documents/VCDS) dans le stockage interne du téléphone.
- Mettre à jour l'APK Lab 1 avec l'APK Lab 2 signée avec la même clé de test.
- Après installation du runtime, choisir Home > Import installed folder
  (également disponible dans Settings). Sélectionner le dossier exact
  contenant VCDS.exe, autoriser l'accès et confirmer.
- Le contenu est copié dans un répertoire temporaire, VCDS.exe est contrôlé
  au format PE, puis l'installation est déplacée. L'ancienne installation
  est conservée à part dans drive_c/.vagwine-folder-imports/backups.
- Les loaders connus et anciens marqueurs de passerelles ne sont pas
  importés automatiquement. Aucun contournement de licence ou modification
  d'exécutable n'est prévu. Une installation importée peut dépendre
  de composants ou paramètres Windows absents du téléphone.
- En cas d'échec, consulter Logs. Ne pas lancer d'opérations véhicule
  avant validation du logiciel et du câble sur banc.

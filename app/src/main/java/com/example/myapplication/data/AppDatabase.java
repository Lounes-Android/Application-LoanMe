package com.example.myapplication.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.Executors;

@Database(entities = {Item.class}, version = 8, exportSchema = false)
@TypeConverters({Converters.class})
public abstract class AppDatabase extends RoomDatabase {
    public abstract ItemDao itemDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase get(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "assos.db"
                            )
                            .fallbackToDestructiveMigration()
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    Executors.newSingleThreadExecutor().execute(() -> {
                                        SharedPreferences sp = context.getSharedPreferences("db_seed_prefs", Context.MODE_PRIVATE);
                                        boolean seeded = sp.getBoolean("seeded_v8", false);

                                        ItemDao dao = AppDatabase.get(context).itemDao();
                                        int count = dao.count();

                                        if (!seeded && count == 0) {
                                            seed(context);
                                            sp.edit().putBoolean("seeded_v8", true).apply();
                                        }
                                    });
                                }

                                private void seed(Context ctx) {
                                    ItemDao dao = AppDatabase.get(ctx).itemDao();
                                    long now = System.currentTimeMillis();

                                    // =========================
                                    // 🎮 JEUX VIDÉO
                                    // =========================
                                    dao.insert(new Item("ELDEN RING", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_elden_ring", "PS5",
                                            "Action-RPG en monde ouvert signé FromSoftware : exploration libre, donjons tentaculaires et combats exigeants contre des boss mémorables. Une direction artistique sombre et envoûtante, portée par une narration fragmentée. Idéal pour qui aime se perdre, progresser et expérimenter des builds.",
                                            "Solo"));
                                    dao.insert(new Item("GTA V", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_gta_v", "PS5",
                                            "Monde ouvert gigantesque à Los Santos avec trois protagonistes aux destins entremêlés. Braquages spectaculaires, activités variées et sens du détail bluffant. Le mode en ligne prolonge l’expérience avec des mises à jour et du jeu en équipe.",
                                            "Solo / Multi"));
                                    dao.insert(new Item("FF VII", false, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ff7", "PS1",
                                            "JRPG culte : suivez Cloud et ses compagnons de Midgar aux confins du monde dans une aventure au système de matéria riche. OST inoubliable et mise en scène marquante pour un classique intemporel. Un pilier du genre à (re)découvrir.",
                                            "Solo"));

                                    // Nouvelles consoles
                                    dao.insert(new Item("Xbox Series X", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_xbox_console", "Xbox",
                                            "Console haut de gamme pensée pour la performance : 4K fluide, SSD ultra-rapide et ray tracing. Démarrages instantanés, Quick Resume et écosystème Game Pass pour un large catalogue. Parfaite pour jouer confortablement et longtemps.",
                                            null));
                                    dao.insert(new Item("PlayStation 5", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_ps5_console", "PS5",
                                            "La PS5 mise sur un SSD fulgurant et la manette DualSense à retours haptiques précis. Exclu­sivités soignées, ray tracing et 4K pour une expérience immersive. Interface claire et fonctionnalités sociales intégrées.",
                                            null));

                                    dao.insert(new Item("Halo Infinite", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_halo", "Xbox",
                                            "Retour du Master Chief dans une campagne semi-ouverte qui mise sur la mobilité grâce au grappin. Gunplay précis, feeling iconique et univers SF héroïque. Multijoueur nerveux et accessible, idéal pour jouer entre amis.",
                                            "Solo / Multi"));
                                    dao.insert(new Item("Call of Duty: Black Ops 7", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_bo7", "PS5",
                                            "FPS rythmé mêlant campagne scénarisée et modes compétitifs rapides. Sensations de tir nettes, progression d’arsenal et cartes à la lisibilité efficace. Un bac à sable d’action calibré pour le jeu en ligne.",
                                            "Solo / Multi"));
                                    dao.insert(new Item("Battlefield 6", false, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_bf6", "PS5",
                                            "Batailles à grande échelle où véhicules, destructions et coopération dictent le rythme. Le chaos émergent crée des moments épiques et imprévus. Une expérience pensée pour les escouades et l’objectif.",
                                            "Multi"));

                                    dao.insert(new Item("The Legend of Zelda: Tears of the Kingdom", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_zelda_totk", "Switch",
                                            "Aventure en monde ouvert où créativité et physique font la différence : assemblez, fusionnez et inventez vos solutions. Exploration verticale du ciel aux profondeurs, énigmes élégantes et ambiance contemplative. Liberté totale pour des découvertes constantes.",
                                            "Solo"));
                                    dao.insert(new Item("Mario Kart 8 Deluxe", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_mk8", "Switch",
                                            "Jeu de course accessible et ultra-fun : circuits inventifs, objets délirants et maîtrise des dérapages. Idéal en local comme en ligne pour des parties rapides et compétitives. Un classique convivial qui ne vieillit pas.",
                                            "Multi"));
                                    dao.insert(new Item("Super Smash Bros. Ultimate", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_smash", "Switch",
                                            "Crossover de combat monumental réunissant des dizaines de licences. Gameplay facile à prendre en main mais profond, modes variés et contenu titanesque. Parfait en soirées comme en compétition.",
                                            "Multi"));
                                    dao.insert(new Item("Animal Crossing: New Horizons", true, now,
                                            AssociationType.JEUX_VIDEO,
                                            "cover_switch_animal_crossing", "Switch",
                                            "Simulation de vie zen sur une île que vous façonnez à votre rythme. Décoration, collecte, artisanat et liens avec des villageois attachants. Saisons en temps réel pour une expérience douce et relaxante.",
                                            "Solo"));

                                    // =========================
                                    // 📚 LECTURE
                                    // =========================
                                    dao.insert(new Item("Le Seigneur des Anneaux - Les Deux Tours", true, now,
                                            AssociationType.LECTURE,
                                            "cover_sda", "Pocket",
                                            "Deuxième tome où la communauté se disperse et poursuit sa quête sous des destins croisés. Bataille du Gouffre de Helm, magie de Fangorn et montée de la menace. Une fresque épique sur l’amitié et le courage.",
                                            "Fantasy"));
                                    dao.insert(new Item("1984 - George Orwell", false, now,
                                            AssociationType.LECTURE,
                                            "cover_1984", "Gallimard",
                                            "Dystopie glaçante où Big Brother surveille et réécrit la vérité. Langage tronqué, pensée contrôlée et résistance fragile composent un avertissement toujours actuel. Un roman majeur sur la liberté et la manipulation.",
                                            "Science-fiction"));
                                    dao.insert(new Item("L’Étranger - Albert Camus", true, now,
                                            AssociationType.LECTURE,
                                            "cover_etranger", "Folio",
                                            "Récit dépouillé suivant Meursault face à l’absurde et à l’indifférence du monde. Écriture claire, émotions retenues et questionnement moral intemporel. Un classique qui interroge le sens et la norme sociale.",
                                            "Philosophie"));
                                    dao.insert(new Item("Le Crime de l’Orient-Express", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orient_express", "Le Livre de Poche",
                                            "Enquête en huis clos à bord d’un train mythique pris dans la neige. Poirot démêle un puzzle d’alibis et de secrets dans une ambiance feutrée. Un modèle de mystère à la mécanique implacable.",
                                            "Policier"));
                                    dao.insert(new Item("Cyrano de Bergerac", true, now,
                                            AssociationType.LECTURE,
                                            "cover_cyrano", "Larousse",
                                            "Pièce flamboyante mêlant panache, honneur et amour impossible. Tirades célèbres, réparties brillantes et émotion sincère autour de Cyrano, Roxane et Christian. Un classique du théâtre français, vibrant et populaire.",
                                            "Théâtre"));
                                    dao.insert(new Item("Ainsi parlait Zarathoustra", false, now,
                                            AssociationType.LECTURE,
                                            "cover_zarathoustra", "Folio Essais",
                                            "Texte philosophique poétique où Nietzsche expose dépassement de soi et re-création des valeurs. Figures, métaphores et aphorismes invitent à une lecture active. Une œuvre dense qui marque durablement la pensée.",
                                            "Philosophie"));
                                    dao.insert(new Item("Harry Potter à l’École des Sorciers", true, now,
                                            AssociationType.LECTURE,
                                            "cover_hp1", "Gallimard Jeunesse",
                                            "Découverte d’un monde magique foisonnant : Poudlard, cours, amitiés et premiers mystères. Initiation chaleureuse au courage et à la loyauté. Un début d’aventure irrésistible pour jeunes et moins jeunes.",
                                            "Jeunesse"));
                                    dao.insert(new Item("Dune - Tome 1", false, now,
                                            AssociationType.LECTURE,
                                            "cover_dune", "Robert Laffont",
                                            "Épopée SF sur Arrakis, planète du précieux épice où politique, écologie et destin s’entremêlent. Paul Atreides affronte intrigues et prophéties dans un désert hostile. Univers riche et visionnaire d’une rare ampleur.",
                                            "Science-fiction"));
                                    dao.insert(new Item("Orgueil et Préjugés", true, now,
                                            AssociationType.LECTURE,
                                            "cover_orgueil_prejuges", "Folio Classique",
                                            "Comédie de mœurs brillante où Elizabeth Bennet et Mr Darcy apprennent à se connaître au-delà des apparences. Dialogues vifs, ironie subtile et critique sociale fine. Un roman romantique intemporel et spirituel.",
                                            "Romance"));
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}

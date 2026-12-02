-- MySQL dump 10.13  Distrib 8.4.7, for Win64 (x86_64)
--
-- Host: localhost    Database: tounsiguide_community
-- ------------------------------------------------------
-- Server version	8.4.7

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `tounsiguide_community`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tounsiguide_community` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tounsiguide_community`;

--
-- Table structure for table `comments`
--

DROP TABLE IF EXISTS `comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `author_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `author_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `post_id` bigint NOT NULL,
  `publication_status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PUBLISHED',
  `restricted_at` datetime(6) DEFAULT NULL,
  `restricted_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `restriction_reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_comments_post` (`post_id`),
  CONSTRAINT `fk_comments_post` FOREIGN KEY (`post_id`) REFERENCES `posts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1088 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comments`
--

LOCK TABLES `comments` WRITE;
/*!40000 ALTER TABLE `comments` DISABLE KEYS */;
INSERT INTO `comments` VALUES (1001,'9f6553b0-0e96-5306-9642-d995b9f79ade','Aymen Khelifi','Totalement d\'accord, la vue est incroyable.','2026-10-17 08:40:00.000000','2026-10-17 08:40:00.000000',101,'PUBLISHED',NULL,NULL,NULL),(1002,'e993e2b3-800d-5bf2-9b35-5f913dd36609','Meriem Jlassi','Petit conseil : le week-end il y a beaucoup de monde, préférez un mardi.','2026-10-17 09:35:00.000000','2026-10-17 09:35:00.000000',101,'PUBLISHED',NULL,NULL,NULL),(1003,'c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','Merci Sarra ! Toute l\'équipe du Café des Délices vous attend.','2026-10-17 13:00:00.000000','2026-10-17 13:00:00.000000',101,'PUBLISHED',NULL,NULL,NULL),(1004,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Le brik y est excellent, oui !','2026-10-26 08:30:00.000000','2026-10-26 08:30:00.000000',102,'PUBLISHED',NULL,NULL,NULL),(1005,'8e1def3a-0118-58f5-b30a-a0d610d9a633','Rania Mejdi','Le jeudi soir c\'est un groupe live, sinon c\'est calme.','2026-11-07 09:00:00.000000','2026-11-07 09:00:00.000000',105,'PUBLISHED',NULL,NULL,NULL),(1006,'e4cd7080-535c-50b6-9dcf-d4a6d60828db','Amira Hamdi','Je crois que tu confonds : le couscous au poisson c\'est au Méditerranée à Sousse, pas au Golfe.','2026-11-04 08:50:00.000000','2026-11-04 08:50:00.000000',106,'PUBLISHED',NULL,NULL,NULL),(1007,'6804713d-db1b-57c6-bef2-15aa8628c1d1','Chaima Jendoubi','Non, il y en a aussi au Golfe le vendredi.','2026-11-04 11:00:00.000000','2026-11-04 11:00:00.000000',106,'PUBLISHED',NULL,NULL,NULL),(1008,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','J\'y étais vendredi dernier, c\'est bien au Golfe !','2026-11-04 13:00:00.000000','2026-11-04 13:00:00.000000',106,'PUBLISHED',NULL,NULL,NULL),(1009,'e4cd7080-535c-50b6-9dcf-d4a6d60828db','Amira Hamdi','Le vendeur est en bas de la rue, devant la pharmacie.','2026-11-01 10:01:00.000000','2026-11-01 10:01:00.000000',107,'PUBLISHED',NULL,NULL,NULL),(1010,'c806574e-73b3-5675-a951-0a407096934f','Youssef Mansour','Ça ressemble beaucoup au Plan B, aux Berges du Lac !','2026-11-08 08:30:00.000000','2026-11-08 08:30:00.000000',108,'PUBLISHED',NULL,NULL,NULL),(1011,'c806574e-73b3-5675-a951-0a407096934f','Youssef Mansour','C\'est Chez Slah, rue de Marseille, non ?','2026-10-22 08:45:00.000000','2026-10-22 08:45:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1012,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Oui exactement !','2026-10-22 09:30:00.000000','2026-10-22 09:30:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1013,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Le meilleur lablabi de Tunis, sans discussion.','2026-10-22 10:00:00.000000','2026-10-22 10:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1014,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Ajoutez un œuf et beaucoup de cumin.','2026-10-22 11:00:00.000000','2026-10-22 11:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1015,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','Il ouvre dès 6 h du matin.','2026-10-22 12:00:00.000000','2026-10-22 12:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1016,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Les prix ont un peu augmenté mais ça reste correct.','2026-10-22 13:00:00.000000','2026-10-22 13:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1017,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','J\'y vais avant chaque match, tradition !','2026-10-22 14:00:00.000000','2026-10-22 14:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1018,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Attention, pas de place assise le dimanche.','2026-10-22 15:00:00.000000','2026-10-22 15:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1019,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Le harissa maison est très fort 🔥','2026-10-22 16:00:00.000000','2026-10-22 16:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1020,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Merci pour l\'adresse, testé ce matin : validé.','2026-10-22 17:00:00.000000','2026-10-22 17:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1021,'4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','On peut aussi commander un fricassé à côté.','2026-10-22 18:00:00.000000','2026-10-22 18:00:00.000000',109,'PUBLISHED',NULL,NULL,NULL),(1022,'c806574e-73b3-5675-a951-0a407096934f','Youssef Mansour','Gammarth ?','2026-10-28 09:00:00.000000','2026-10-28 09:00:00.000000',110,'PUBLISHED',NULL,NULL,NULL),(1023,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Non, c\'était à la Marsa en fait.','2026-10-28 10:00:00.000000','2026-10-28 10:00:00.000000',110,'PUBLISHED',NULL,NULL,NULL),(1024,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Le Bardo ? La salle de Virgile est magnifique.','2026-11-11 08:20:00.000000','2026-11-11 08:20:00.000000',111,'PUBLISHED',NULL,NULL,NULL),(1025,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','C\'était Dar El Jeld, j\'y étais aussi !','2026-11-09 08:30:00.000000','2026-11-09 08:30:00.000000',113,'PUBLISHED',NULL,NULL,NULL),(1026,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Je dirais plutôt Restaurant El Ali, la terrasse sur les toits.','2026-11-09 09:10:00.000000','2026-11-09 09:10:00.000000',113,'PUBLISHED',NULL,NULL,NULL),(1027,'9977b167-bfd1-5ced-8dc8-ca3b988ead7b','Nizar Hadded','El Jem bien sûr !','2026-10-20 08:30:00.000000','2026-10-20 08:30:00.000000',115,'PUBLISHED',NULL,NULL,NULL),(1028,'91cf68ba-3f56-589d-9b6b-32f28ee5b7cb','Tarek Bahri','Le parc du Belvédère, et le zoo juste à côté.','2026-11-14 08:15:00.000000','2026-11-14 08:15:00.000000',117,'PUBLISHED',NULL,NULL,NULL),(1029,'9f6553b0-0e96-5306-9642-d995b9f79ade','Aymen Khelifi','Carthage Land est sympa pour les plus jeunes.','2026-11-14 08:40:00.000000','2026-11-14 08:40:00.000000',117,'PUBLISHED',NULL,NULL,NULL),(1030,'eb23b38f-cf89-5d05-8150-93399e3a4182','Skander Ben Amor','Sfax, sans hésiter !','2026-11-05 08:20:00.000000','2026-11-05 08:20:00.000000',124,'PUBLISHED',NULL,NULL,NULL),(1031,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Hors de question, Tunis forever.','2026-11-05 08:25:00.000000','2026-11-05 08:25:00.000000',124,'PUBLISHED',NULL,NULL,NULL),(1032,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Très propre, beaucoup d\'artisans.','2026-11-10 08:30:00.000000','2026-11-10 08:30:00.000000',125,'PUBLISHED',NULL,NULL,NULL),(1033,'84e86cfa-67f6-54ec-a85b-d83c48b39624','Walid Kefi','Seuls les idiots vont dans ce marché, vous êtes tous des pigeons.','2026-11-10 08:50:00.000000','2026-11-10 08:50:00.000000',125,'RESTRICTED','2026-11-11 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Insultes envers les membres.'),(1034,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','Achetez vos souvenirs moins chers sur mon compte Instagram @souvenirs_pas_chers !','2026-11-10 09:20:00.000000','2026-11-10 09:20:00.000000',125,'PUBLISHED',NULL,NULL,NULL),(1035,'8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','Merci pour ce beau message, joyeux anniversaire à votre maman !','2026-10-14 11:20:00.000000','2026-10-14 11:20:00.000000',126,'PUBLISHED',NULL,NULL,NULL),(1036,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Il faut réserver ?','2026-10-07 23:45:02.000000','2026-10-07 23:45:02.000000',133,'PUBLISHED',NULL,NULL,NULL),(1037,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Merci pour le partage !','2026-10-09 00:01:48.000000','2026-10-09 00:01:48.000000',134,'PUBLISHED',NULL,NULL,NULL),(1038,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Il faut réserver ?','2026-10-09 00:46:48.000000','2026-10-09 00:46:48.000000',134,'PUBLISHED',NULL,NULL,NULL),(1039,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','C\'est ouvert le vendredi ?','2026-10-09 01:31:48.000000','2026-10-09 01:31:48.000000',134,'PUBLISHED',NULL,NULL,NULL),(1040,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Il faut réserver ?','2026-10-10 01:00:08.000000','2026-10-10 01:00:08.000000',135,'PUBLISHED',NULL,NULL,NULL),(1041,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','Accessible en transport en commun ?','2026-10-10 01:45:08.000000','2026-10-10 01:45:08.000000',135,'PUBLISHED',NULL,NULL,NULL),(1042,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Magnifique 😍','2026-10-10 02:30:08.000000','2026-10-10 02:30:08.000000',135,'PUBLISHED',NULL,NULL,NULL),(1043,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Il faut réserver ?','2026-10-11 22:01:24.000000','2026-10-11 22:01:24.000000',137,'PUBLISHED',NULL,NULL,NULL),(1044,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Magnifique 😍','2026-10-11 22:46:24.000000','2026-10-11 22:46:24.000000',137,'PUBLISHED',NULL,NULL,NULL),(1045,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Je confirme, très bien.','2026-10-13 13:52:48.000000','2026-10-13 13:52:48.000000',139,'PUBLISHED',NULL,NULL,NULL),(1046,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Un peu cher à mon avis.','2026-10-13 14:37:48.000000','2026-10-13 14:37:48.000000',139,'PUBLISHED',NULL,NULL,NULL),(1047,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','C\'est ouvert le vendredi ?','2026-10-14 23:55:55.000000','2026-10-14 23:55:55.000000',140,'PUBLISHED',NULL,NULL,NULL),(1048,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Super adresse, j\'y suis allé aussi.','2026-10-15 00:40:55.000000','2026-10-15 00:40:55.000000',140,'PUBLISHED',NULL,NULL,NULL),(1049,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Merci pour le partage !','2026-10-15 13:58:04.000000','2026-10-15 13:58:04.000000',141,'PUBLISHED',NULL,NULL,NULL),(1050,'4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','Merci pour le partage !','2026-10-15 14:43:04.000000','2026-10-15 14:43:04.000000',141,'PUBLISHED',NULL,NULL,NULL),(1051,'c7d65f77-08b8-54ef-9f5b-81c9b853bbf6','Asma Guesmi','C\'est ouvert le vendredi ?','2026-10-15 15:28:04.000000','2026-10-15 15:28:04.000000',141,'PUBLISHED',NULL,NULL,NULL),(1052,'9977b167-bfd1-5ced-8dc8-ca3b988ead7b','Nizar Hadded','Il faut réserver ?','2026-10-18 14:29:06.000000','2026-10-18 14:29:06.000000',144,'PUBLISHED',NULL,NULL,NULL),(1053,'f800ae45-6c75-5184-8c06-6d5098823af9','Olfa Karoui','C\'est ouvert le vendredi ?','2026-10-18 15:14:06.000000','2026-10-18 15:14:06.000000',144,'PUBLISHED',NULL,NULL,NULL),(1054,'0bc4c889-2a06-5fa6-9a50-ea8dee69e237','Seif Eddine Mzali','Je confirme, très bien.','2026-10-18 15:59:06.000000','2026-10-18 15:59:06.000000',144,'PUBLISHED',NULL,NULL,NULL),(1055,'f800ae45-6c75-5184-8c06-6d5098823af9','Olfa Karoui','Je note pour mon prochain voyage.','2026-10-19 11:15:54.000000','2026-10-19 11:15:54.000000',145,'PUBLISHED',NULL,NULL,NULL),(1056,'0bc4c889-2a06-5fa6-9a50-ea8dee69e237','Seif Eddine Mzali','C\'est ouvert le vendredi ?','2026-10-19 12:00:54.000000','2026-10-19 12:00:54.000000',145,'PUBLISHED',NULL,NULL,NULL),(1057,'14b0f435-9bcc-5057-8aa5-5c8e247de5c2','Hiba Sfar','Un peu cher à mon avis.','2026-10-19 12:45:54.000000','2026-10-19 12:45:54.000000',145,'PUBLISHED',NULL,NULL,NULL),(1058,'91cf68ba-3f56-589d-9b6b-32f28ee5b7cb','Tarek Bahri','Magnifique 😍','2026-10-23 06:33:14.000000','2026-10-23 06:33:14.000000',148,'PUBLISHED',NULL,NULL,NULL),(1059,'9f6553b0-0e96-5306-9642-d995b9f79ade','Aymen Khelifi','Prix raisonnables ?','2026-10-23 07:18:14.000000','2026-10-23 07:18:14.000000',148,'PUBLISHED',NULL,NULL,NULL),(1060,'e993e2b3-800d-5bf2-9b35-5f913dd36609','Meriem Jlassi','Je confirme, très bien.','2026-10-23 08:03:14.000000','2026-10-23 08:03:14.000000',148,'PUBLISHED',NULL,NULL,NULL),(1061,'9f6553b0-0e96-5306-9642-d995b9f79ade','Aymen Khelifi','Je confirme, très bien.','2026-10-24 04:33:59.000000','2026-10-24 04:33:59.000000',149,'PUBLISHED',NULL,NULL,NULL),(1062,'e993e2b3-800d-5bf2-9b35-5f913dd36609','Meriem Jlassi','Je note pour mon prochain voyage.','2026-10-24 05:18:59.000000','2026-10-24 05:18:59.000000',149,'PUBLISHED',NULL,NULL,NULL),(1063,'f9d57666-0c4b-5dd7-a27f-014e445e888c','Oussama Dridi','Accessible en transport en commun ?','2026-10-25 15:46:33.000000','2026-10-25 15:46:33.000000',151,'PUBLISHED',NULL,NULL,NULL),(1064,'7b207fde-49c1-5c2e-bb50-f76c97beee4b','Yasmine Feki','Il faut réserver ?','2026-10-25 16:31:33.000000','2026-10-25 16:31:33.000000',151,'PUBLISHED',NULL,NULL,NULL),(1065,'8e1def3a-0118-58f5-b30a-a0d610d9a633','Rania Mejdi','C\'est ouvert le vendredi ?','2026-10-28 08:46:48.000000','2026-10-28 08:46:48.000000',154,'PUBLISHED',NULL,NULL,NULL),(1066,'6804713d-db1b-57c6-bef2-15aa8628c1d1','Chaima Jendoubi','Merci pour le partage !','2026-10-28 09:31:48.000000','2026-10-28 09:31:48.000000',154,'PUBLISHED',NULL,NULL,NULL),(1067,'6804713d-db1b-57c6-bef2-15aa8628c1d1','Chaima Jendoubi','C\'est ouvert le vendredi ?','2026-10-29 12:59:24.000000','2026-10-29 12:59:24.000000',155,'PUBLISHED',NULL,NULL,NULL),(1068,'eb23b38f-cf89-5d05-8150-93399e3a4182','Skander Ben Amor','Magnifique 😍','2026-10-29 13:44:24.000000','2026-10-29 13:44:24.000000',155,'PUBLISHED',NULL,NULL,NULL),(1069,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Magnifique 😍','2026-10-29 14:29:24.000000','2026-10-29 14:29:24.000000',155,'PUBLISHED',NULL,NULL,NULL),(1070,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Merci pour le partage !','2026-10-31 17:14:23.000000','2026-10-31 17:14:23.000000',157,'PUBLISHED',NULL,NULL,NULL),(1071,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Je confirme, très bien.','2026-10-31 17:59:23.000000','2026-10-31 17:59:23.000000',157,'PUBLISHED',NULL,NULL,NULL),(1072,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Accessible en transport en commun ?','2026-10-31 18:44:23.000000','2026-10-31 18:44:23.000000',157,'PUBLISHED',NULL,NULL,NULL),(1073,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Je note pour mon prochain voyage.','2026-11-01 15:46:31.000000','2026-11-01 15:46:31.000000',158,'PUBLISHED',NULL,NULL,NULL),(1074,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Merci pour le partage !','2026-11-01 16:31:31.000000','2026-11-01 16:31:31.000000',158,'PUBLISHED',NULL,NULL,NULL),(1075,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Merci pour le partage !','2026-11-03 00:44:45.000000','2026-11-03 00:44:45.000000',159,'PUBLISHED',NULL,NULL,NULL),(1076,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Je note pour mon prochain voyage.','2026-11-04 10:15:19.000000','2026-11-04 10:15:19.000000',161,'PUBLISHED',NULL,NULL,NULL),(1077,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Il faut réserver ?','2026-11-04 11:00:19.000000','2026-11-04 11:00:19.000000',161,'PUBLISHED',NULL,NULL,NULL),(1078,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Je confirme, très bien.','2026-11-04 11:45:19.000000','2026-11-04 11:45:19.000000',161,'PUBLISHED',NULL,NULL,NULL),(1079,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Je confirme, très bien.','2026-11-05 10:24:12.000000','2026-11-05 10:24:12.000000',162,'PUBLISHED',NULL,NULL,NULL),(1080,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Il faut réserver ?','2026-11-05 11:09:12.000000','2026-11-05 11:09:12.000000',162,'PUBLISHED',NULL,NULL,NULL),(1081,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Merci pour le partage !','2026-11-05 11:54:12.000000','2026-11-05 11:54:12.000000',162,'PUBLISHED',NULL,NULL,NULL),(1082,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Un peu cher à mon avis.','2026-11-06 11:02:11.000000','2026-11-06 11:02:11.000000',163,'PUBLISHED',NULL,NULL,NULL),(1083,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','C\'est ouvert le vendredi ?','2026-11-06 11:47:11.000000','2026-11-06 11:47:11.000000',163,'PUBLISHED',NULL,NULL,NULL),(1084,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Je note pour mon prochain voyage.','2026-11-07 20:52:09.000000','2026-11-07 20:52:09.000000',164,'PUBLISHED',NULL,NULL,NULL),(1085,'4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','Accessible en transport en commun ?','2026-11-10 06:44:19.000000','2026-11-10 06:44:19.000000',166,'PUBLISHED',NULL,NULL,NULL),(1086,'9977b167-bfd1-5ced-8dc8-ca3b988ead7b','Nizar Hadded','C\'est ouvert le vendredi ?','2026-11-12 01:09:51.000000','2026-11-12 01:09:51.000000',168,'PUBLISHED',NULL,NULL,NULL),(1087,'f800ae45-6c75-5184-8c06-6d5098823af9','Olfa Karoui','Magnifique 😍','2026-11-12 01:54:51.000000','2026-11-12 01:54:51.000000',168,'PUBLISHED',NULL,NULL,NULL);
/*!40000 ALTER TABLE `comments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dummy_locations`
--

DROP TABLE IF EXISTS `dummy_locations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dummy_locations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `city` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dummy_locations`
--

LOCK TABLES `dummy_locations` WRITE;
/*!40000 ALTER TABLE `dummy_locations` DISABLE KEYS */;
/*!40000 ALTER TABLE `dummy_locations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `media`
--

DROP TABLE IF EXISTS `media`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `media` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `comment_id` bigint DEFAULT NULL,
  `content_type` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `owner_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `position` int NOT NULL,
  `post_id` bigint DEFAULT NULL,
  `size_bytes` bigint NOT NULL,
  `storage_key` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` enum('IMAGE','VIDEO') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_media_post` (`post_id`),
  KEY `idx_media_comment` (`comment_id`),
  KEY `idx_media_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `media`
--

LOCK TABLES `media` WRITE;
/*!40000 ALTER TABLE `media` DISABLE KEYS */;
/*!40000 ALTER TABLE `media` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `moderation_decisions`
--

DROP TABLE IF EXISTS `moderation_decisions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `moderation_decisions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` enum('DISMISS','RESTORE','RESTRICT') COLLATE utf8mb4_unicode_ci NOT NULL,
  `actor_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `actor_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reports_closed` int NOT NULL,
  `target_id` bigint NOT NULL,
  `target_type` enum('COMMENT','POST') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_moderation_target` (`target_type`,`target_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `moderation_decisions`
--

LOCK TABLES `moderation_decisions` WRITE;
/*!40000 ALTER TABLE `moderation_decisions` DISABLE KEYS */;
INSERT INTO `moderation_decisions` VALUES (1,'RESTRICT','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','2026-11-08 08:00:00.000000','Propos diffamatoires sans aucun élément vérifiable.',3,121,'POST'),(2,'RESTRICT','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-10-30 08:00:00.000000','Avis potentiellement faux, en attente de vérification.',1,122,'POST'),(3,'RESTORE','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','2026-10-31 08:00:00.000000','Vérifié : avis client authentique, critique mais légitime.',0,122,'POST'),(4,'DISMISS','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-11-07 08:00:00.000000','Simple débat humoristique, rien d\'offensant.',1,124,'POST'),(5,'RESTRICT','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','2026-11-11 08:00:00.000000','Insultes envers les membres.',2,1033,'COMMENT');
/*!40000 ALTER TABLE `moderation_decisions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `posts`
--

DROP TABLE IF EXISTS `posts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `posts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `author_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `author_name` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` varchar(2000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `location_id` bigint DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `google_place_id` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `place_address` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `place_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `deleted_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `publication_status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PUBLISHED',
  `restricted_at` datetime(6) DEFAULT NULL,
  `restricted_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `restriction_reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `module_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=172 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `posts`
--

LOCK TABLES `posts` WRITE;
/*!40000 ALTER TABLE `posts` DISABLE KEYS */;
INSERT INTO `posts` VALUES (101,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Le thé aux pignons du Café des Délices, face à la mer au coucher du soleil… Ça reste mon endroit préféré de Sidi Bou Saïd. Venez avant 18 h pour avoir une place en terrasse.','2026-10-17 08:00:00.000000',1,'2026-10-17 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,1),(102,'f9d57666-0c4b-5dd7-a27f-014e445e888c','Oussama Dridi','Brik à l\'œuf parfait et vue sur le golfe. Service un peu lent mais ça vaut le coup.','2026-10-26 08:00:00.000000',1,'2026-10-26 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(103,'7b207fde-49c1-5c2e-bb50-f76c97beee4b','Yasmine Feki','Nouvelle carte de jus frais au Café des Délices : citronnade à la menthe top 🍋','2026-11-12 08:00:00.000000',1,'2026-11-12 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(104,'84e86cfa-67f6-54ec-a85b-d83c48b39624','Walid Kefi','Venez tous au Café des Délices, promo -50 % avec le code WALID50 sur mon site www.promo-walid.tn !!! Partagez !!!','2026-11-10 08:00:00.000000',1,'2026-11-10 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(105,'c135e1bc-3ccf-530a-946e-7c7922b02cc8','Bilel Ounis','Ambiance musicale le soir au Café des Délices, un peu trop forte à mon goût.','2026-11-07 08:00:00.000000',1,'2026-11-07 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(106,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Couscous au poisson incroyable au Golfe, et le service est adorable.','2026-11-04 08:00:00.000000',4,'2026-11-04 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(107,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Les meilleures bambalouni de Sidi Bou Saïd sont au Café des Nattes !','2026-11-01 08:00:00.000000',2,'2026-11-01 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(108,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Un café calme avec du Wi-Fi rapide près du Lac ? J\'ai trouvé un endroit génial mais j\'ai oublié le nom…','2026-11-08 08:00:00.000000',NULL,'2026-11-08 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,1),(109,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Lablabi du matin dans une petite gargote près de la gare, 2,5 DT le bol. Le paradis.','2026-10-22 08:00:00.000000',NULL,'2026-10-22 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(110,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Superbe journée à la plage avec les enfants, eau claire et peu de monde.','2026-10-28 08:00:00.000000',NULL,'2026-10-28 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,3),(111,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','Visite du musée ce matin, les mosaïques sont à couper le souffle.','2026-11-11 08:00:00.000000',NULL,'2026-11-11 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(112,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Quelqu\'un sait si le Port El Kantaoui est agréable en novembre ? Je pense y aller ce week-end.','2026-11-13 08:00:00.000000',NULL,'2026-11-13 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(113,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Ftour entre amis dans une maison traditionnelle de la Médina, cadre magnifique.','2026-11-09 08:00:00.000000',NULL,'2026-11-09 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(114,'4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','Coucher de soleil sur le Chott el-Jérid, le désert devient rose. Inoubliable.','2026-10-21 08:00:00.000000',24,'2026-10-21 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(115,'c7d65f77-08b8-54ef-9f5b-81c9b853bbf6','Asma Guesmi','Le colisée le plus impressionnant que j\'aie vu, mieux conservé que Rome !','2026-10-20 08:00:00.000000',NULL,'2026-10-20 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(116,'f800ae45-6c75-5184-8c06-6d5098823af9','Olfa Karoui','Soirée magnifique dans un riad avec piscine, je recommande !','2026-10-29 08:00:00.000000',22,'2026-10-29 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(117,'14b0f435-9bcc-5057-8aa5-5c8e247de5c2','Hiba Sfar','Vous avez des idées de sorties à faire avec des enfants de 5 et 8 ans ce week-end à Tunis ?','2026-11-14 08:00:00.000000',NULL,'2026-11-14 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(118,'7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','Petite question : quel est votre plat tunisien préféré pour le ftour ? Moi c\'est la chorba frik.','2026-11-15 08:00:00.000000',NULL,'2026-11-15 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(119,'e993e2b3-800d-5bf2-9b35-5f913dd36609','Meriem Jlassi','Le Musée du Bardo est fermé le lundi. (Modifié : horaires d\'été jusqu\'à 17 h.)','2026-10-31 08:00:00.000000',8,'2026-10-31 18:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(120,'f9d57666-0c4b-5dd7-a27f-014e445e888c','Oussama Dridi','Publication de test à supprimer, merci de ne pas en tenir compte.','2026-11-02 08:00:00.000000',27,'2026-11-02 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,'2026-11-03 08:00:00.000000','f9d57666-0c4b-5dd7-a27f-014e445e888c','DELETED',NULL,NULL,NULL,NULL),(121,'84e86cfa-67f6-54ec-a85b-d83c48b39624','Walid Kefi','ARNAQUE !!! Ce restaurant vole ses clients, les serveurs sont des voleurs, n\'y allez JAMAIS sinon vous le regretterez !!!','2026-11-06 08:00:00.000000',26,'2026-11-06 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'RESTRICTED','2026-11-08 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Propos diffamatoires sans aucun élément vérifiable.',NULL),(122,'7b207fde-49c1-5c2e-bb50-f76c97beee4b','Yasmine Feki','Prix des chambres très élevés pour ce qu\'on a, mais le petit-déjeuner est excellent.','2026-10-27 08:00:00.000000',13,'2026-10-27 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(123,'8e1def3a-0118-58f5-b30a-a0d610d9a633','Rania Mejdi','GAGNEZ UN SÉJOUR À DJERBA !!! Likez et commentez pour participer, tirage demain !!!','2026-11-14 08:00:00.000000',14,'2026-11-14 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(124,'6804713d-db1b-57c6-bef2-15aa8628c1d1','Chaima Jendoubi','Le kafteji de Sfax est meilleur que celui de Tunis, débat ouvert 😄','2026-11-05 08:00:00.000000',25,'2026-11-05 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(125,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Que pensez-vous du nouveau marché de la Médina de Sousse ?','2026-11-10 08:00:00.000000',16,'2026-11-10 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(126,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Dîner à Dar El Jeld pour l\'anniversaire de ma mère : cadre somptueux, couscous royal parfait.','2026-10-14 08:00:00.000000',3,'2026-10-14 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(127,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Réservation conseillée le week-end à Dar El Jeld, c\'est complet très vite.','2026-11-13 08:00:00.000000',3,'2026-11-13 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(128,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Chambre avec patio et petit-déjeuner djerbien au Dar Dhiafa, accueil chaleureux.','2026-10-25 08:00:00.000000',13,'2026-10-25 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,3),(129,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Thé à la menthe et chicha sur les nattes du Café M\'rabet, au cœur des souks.','2026-11-07 08:00:00.000000',6,'2026-11-07 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(130,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Le Golfe : poisson grillé du jour, prix raisonnables pour la Marsa.','2026-11-03 08:00:00.000000',4,'2026-11-03 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(131,'7aedd95b-1e69-5464-b0e5-37c61f2accab','Karim Jaziri','Mon café préféré pour travailler à la Marsa : Saf Saf, sous le vieux puits.','2026-11-07 08:00:00.000000',5,'2026-11-07 08:00:00.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,1),(132,'7b207fde-49c1-5c2e-bb50-f76c97beee4b','Yasmine Feki','Balade dans les souks de la Médina, les ruelles près de la Zitouna sont magnifiques le matin.','2026-10-06 13:02:55.000000',9,'2026-10-06 13:02:55.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(133,'c135e1bc-3ccf-530a-946e-7c7922b02cc8','Bilel Ounis','Les thermes d\'Antonin à Carthage, à voir absolument avec un guide.','2026-10-07 23:15:02.000000',10,'2026-10-07 23:15:02.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(134,'8e1def3a-0118-58f5-b30a-a0d610d9a633','Rania Mejdi','Plage de la Marsa bondée cet été mais super propre ce matin.','2026-10-08 23:31:48.000000',11,'2026-10-08 23:31:48.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,3),(135,'6804713d-db1b-57c6-bef2-15aa8628c1d1','Chaima Jendoubi','Gammarth en semaine : sable fin, eau calme, parfait pour nager.','2026-10-10 00:30:08.000000',12,'2026-10-10 00:30:08.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,3),(136,'eb23b38f-cf89-5d05-8150-93399e3a4182','Skander Ben Amor','Houmt Souk : achetez vos poteries à Guellala, juste à côté, c\'est moins cher.','2026-10-10 20:03:16.000000',14,'2026-10-10 20:03:16.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(137,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Sidi Mahrez, la plus belle plage de Djerba selon moi, eau turquoise.','2026-10-11 21:31:24.000000',15,'2026-10-11 21:31:24.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,3),(138,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Les remparts de la Médina de Sousse au coucher du soleil, quelle vue !','2026-10-12 21:23:02.000000',16,'2026-10-12 21:23:02.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(139,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Fruits de mer frais au port, service rapide et souriant.','2026-10-13 13:22:48.000000',17,'2026-10-13 13:22:48.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(140,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','Promenade sur le port de plaisance, plein de cafés et glaciers.','2026-10-14 23:25:55.000000',18,'2026-10-14 23:25:55.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(141,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','La médina de Hammamet est petite mais charmante, et le fort offre une belle vue.','2026-10-15 13:28:04.000000',19,'2026-10-15 13:28:04.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(142,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Yasmine Hammamet : idéal avec les enfants, attractions et plage au même endroit.','2026-10-16 17:29:33.000000',20,'2026-10-16 17:29:33.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(143,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Café Sidi Bouhdid, thé sur la plage au pied du fort, un classique.','2026-10-17 12:37:15.000000',21,'2026-10-17 12:37:15.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,1),(144,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Les briques de Ouled El Hadef forment des motifs incroyables, à visiter tôt le matin.','2026-10-18 13:59:06.000000',23,'2026-10-18 13:59:06.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(145,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Médina de Sfax très authentique, moins touristique que Tunis.','2026-10-19 10:45:54.000000',25,'2026-10-19 10:45:54.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(146,'4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','Le Corail à Sfax : poulpe grillé à tomber.','2026-10-20 13:01:48.000000',26,'2026-10-20 13:01:48.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(147,'c7d65f77-08b8-54ef-9f5b-81c9b853bbf6','Asma Guesmi','Avenue Bourguiba illuminée pour les fêtes, très belle ambiance le soir.','2026-10-21 18:01:12.000000',27,'2026-10-21 18:01:12.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(148,'9977b167-bfd1-5ced-8dc8-ca3b988ead7b','Nizar Hadded','Plan B : Wi-Fi rapide, prises à chaque table, idéal pour travailler.','2026-10-23 06:03:14.000000',29,'2026-10-23 06:03:14.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,1),(149,'f800ae45-6c75-5184-8c06-6d5098823af9','Olfa Karoui','El Jem en fin d\'après-midi : presque personne et une lumière dorée.','2026-10-24 04:03:59.000000',30,'2026-10-24 04:03:59.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(150,'0bc4c889-2a06-5fa6-9a50-ea8dee69e237','Seif Eddine Mzali','Café des Nattes : on monte les escaliers, on s\'assoit sur les nattes, on oublie tout.','2026-10-24 19:08:25.000000',2,'2026-10-24 19:08:25.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(151,'14b0f435-9bcc-5057-8aa5-5c8e247de5c2','Hiba Sfar','Le Bardo avec des enfants : prévoir 2 h, ils ont adoré les mosaïques d\'animaux.','2026-10-25 15:16:33.000000',8,'2026-10-25 15:16:33.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(152,'91cf68ba-3f56-589d-9b6b-32f28ee5b7cb','Tarek Bahri','Restaurant El Ali : terrasse sur les toits de la Médina, vue sur la Zitouna.','2026-10-26 13:33:04.000000',7,'2026-10-26 13:33:04.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(153,'9f6553b0-0e96-5306-9642-d995b9f79ade','Aymen Khelifi','Chez Slah toujours au top pour le lablabi, même à 7 h du matin.','2026-10-28 07:54:16.000000',28,'2026-10-28 07:54:16.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(154,'e993e2b3-800d-5bf2-9b35-5f913dd36609','Meriem Jlassi','Footing sur la corniche de la Marsa au lever du soleil, que du bonheur.','2026-10-28 08:16:48.000000',11,'2026-10-28 08:16:48.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(155,'f9d57666-0c4b-5dd7-a27f-014e445e888c','Oussama Dridi','Visite de la Grande Mosquée de Sousse, tenue correcte exigée.','2026-10-29 12:29:24.000000',16,'2026-10-29 12:29:24.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4),(156,'7b207fde-49c1-5c2e-bb50-f76c97beee4b','Yasmine Feki','Parc d\'attractions de Yasmine : trop de monde le samedi, venez le dimanche matin.','2026-10-31 00:46:04.000000',20,'2026-10-31 00:46:04.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(157,'c135e1bc-3ccf-530a-946e-7c7922b02cc8','Bilel Ounis','Quelle appli utilisez-vous pour les louages entre Tunis et Sousse ?','2026-10-31 16:44:23.000000',NULL,'2026-10-31 16:44:23.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(158,'8e1def3a-0118-58f5-b30a-a0d610d9a633','Rania Mejdi','Conseils pour un premier voyage dans le Sud : 3 jours suffisent pour Tozeur et Douz ?','2026-11-01 15:16:31.000000',NULL,'2026-11-01 15:16:31.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(159,'6804713d-db1b-57c6-bef2-15aa8628c1d1','Chaima Jendoubi','Où trouver un bon makroudh à Tunis ? Je cherche une adresse comme à Kairouan.','2026-11-03 00:14:45.000000',NULL,'2026-11-03 00:14:45.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,2),(160,'eb23b38f-cf89-5d05-8150-93399e3a4182','Skander Ben Amor','Vous connaissez une plage calme près de Bizerte pour le week-end ?','2026-11-03 21:15:48.000000',NULL,'2026-11-03 21:15:48.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,3),(161,'a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','Recommandations de cafés ouverts tard le soir à La Marsa ?','2026-11-04 09:45:19.000000',NULL,'2026-11-04 09:45:19.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,1),(162,'e84e2181-4890-5ff8-b0b1-57afbf6df415','Achraf Hammami','Un bon restaurant de poisson à Sfax pas trop cher ?','2026-11-05 09:54:12.000000',NULL,'2026-11-05 09:54:12.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(163,'d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','Activités pour un anniversaire d\'enfant à Tunis ? Merci d\'avance !','2026-11-06 10:32:11.000000',NULL,'2026-11-06 10:32:11.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(164,'25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','Lever de soleil sur le Chott, prévoir une veste, il fait froid à 6 h.','2026-11-07 20:22:09.000000',24,'2026-11-07 20:22:09.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(165,'e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','Le patio du Dar Dhiafa est un vrai havre de paix.','2026-11-08 16:21:51.000000',13,'2026-11-08 16:21:51.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(166,'fc9f6f21-4113-5bd0-a4af-e5145a583af1','Ghassen Toumi','Dar El Jeld : réservez une table près de la fontaine.','2026-11-10 06:14:19.000000',3,'2026-11-10 06:14:19.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(167,'d31ba521-1a11-5620-b5c1-9e959457b037','Sirine Ladhari','Café M\'rabet : le café turc est servi avec une petite douceur, adorable.','2026-11-10 08:51:42.000000',6,'2026-11-10 08:51:42.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(168,'afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','Terrasse du Golfe à midi, ombre et brise marine.','2026-11-12 00:39:51.000000',4,'2026-11-12 00:39:51.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(169,'cd7603bc-93fb-564c-8960-5988dd0ff8c5','Dorra Ellouze','Marché aux poissons de Houmt Souk le matin, les enchères sont un spectacle.','2026-11-13 05:58:07.000000',14,'2026-11-13 05:58:07.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,NULL),(170,'4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','Croisière en bateau pirate depuis El Kantaoui, les enfants ont adoré.','2026-11-14 06:49:59.000000',18,'2026-11-14 06:49:59.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,5),(171,'c7d65f77-08b8-54ef-9f5b-81c9b853bbf6','Asma Guesmi','Les chéchias de Souk Echaouachine, un savoir-faire unique.','2026-11-14 19:47:36.000000',9,'2026-11-14 19:47:36.000000',NULL,NULL,NULL,NULL,NULL,NULL,NULL,'PUBLISHED',NULL,NULL,NULL,4);
/*!40000 ALTER TABLE `posts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reports`
--

DROP TABLE IF EXISTS `reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reports` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `decided_at` datetime(6) DEFAULT NULL,
  `decided_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `decided_by_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `decision_reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `detail` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `post_id` bigint NOT NULL,
  `reason` enum('FALSE_INFO','OFFENSIVE','OTHER','SPAM') COLLATE utf8mb4_unicode_ci NOT NULL,
  `reporter_id` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reporter_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` enum('ACTIONED','DISMISSED','OPEN') COLLATE utf8mb4_unicode_ci NOT NULL,
  `target_id` bigint NOT NULL,
  `target_type` enum('COMMENT','POST') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_reports_status` (`status`),
  KEY `idx_reports_target` (`target_type`,`target_id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reports`
--

LOCK TABLES `reports` WRITE;
/*!40000 ALTER TABLE `reports` DISABLE KEYS */;
INSERT INTO `reports` VALUES (1,'2026-11-06 20:00:00.000000','2026-11-08 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','Propos diffamatoires sans aucun élément vérifiable.','Insultes envers le personnel.',121,'OFFENSIVE','77679bc7-1057-5de5-859d-323807dc0cb7','Hatem Bouzid','ACTIONED',121,'POST'),(2,'2026-11-07 03:12:00.000000','2026-11-08 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','Propos diffamatoires sans aucun élément vérifiable.',NULL,121,'FALSE_INFO','c135e1bc-3ccf-530a-946e-7c7922b02cc8','Bilel Ounis','ACTIONED',121,'POST'),(3,'2026-11-07 08:00:00.000000','2026-11-08 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','Propos diffamatoires sans aucun élément vérifiable.','Diffamation.',121,'OFFENSIVE','a4e46966-9430-5829-a923-acf63994d81a','Mariem Bouaziz','ACTIONED',121,'POST'),(4,'2026-10-29 08:00:00.000000','2026-10-30 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','Avis potentiellement faux, en attente de vérification.','Les prix annoncés sont faux.',122,'FALSE_INFO','f800ae45-6c75-5184-8c06-6d5098823af9','Olfa Karoui','ACTIONED',122,'POST'),(5,'2026-11-14 20:00:00.000000',NULL,NULL,NULL,NULL,'Faux concours pour collecter des likes.',123,'SPAM','77679bc7-1057-5de5-859d-323807dc0cb7','Hatem Bouzid','OPEN',123,'POST'),(6,'2026-11-15 03:12:00.000000',NULL,NULL,NULL,NULL,NULL,123,'SPAM','afae1eab-0abe-532d-9d60-b2d3f00b07d4','Wassim Chebbi','OPEN',123,'POST'),(7,'2026-11-15 12:48:00.000000',NULL,NULL,NULL,NULL,'L\'hôtel n\'organise aucun concours.',123,'FALSE_INFO','4c2544ab-c28b-5ca1-beee-fb522eea8eb0','Mohamed Aziz Rekik','OPEN',123,'POST'),(8,'2026-11-06 08:00:00.000000','2026-11-07 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','Simple débat humoristique, rien d\'offensant.','Moquerie envers les Tunisois.',124,'OFFENSIVE','0bc4c889-2a06-5fa6-9a50-ea8dee69e237','Seif Eddine Mzali','DISMISSED',124,'POST'),(9,'2026-11-10 20:00:00.000000','2026-11-11 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','Insultes envers les membres.','Insulte les membres.',125,'OFFENSIVE','d33b629a-adf7-5379-ab39-0b2a131d673c','Eya Mabrouk','ACTIONED',1033,'COMMENT'),(10,'2026-11-11 00:48:00.000000','2026-11-11 08:00:00.000000','c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','Salma Ayari','Insultes envers les membres.',NULL,125,'OFFENSIVE','77679bc7-1057-5de5-859d-323807dc0cb7','Hatem Bouzid','ACTIONED',1033,'COMMENT'),(11,'2026-11-12 08:00:00.000000',NULL,NULL,NULL,NULL,'Publicité pour un compte Instagram.',125,'SPAM','77679bc7-1057-5de5-859d-323807dc0cb7','Hatem Bouzid','OPEN',1034,'COMMENT'),(12,'2026-11-11 08:00:00.000000',NULL,NULL,NULL,NULL,'Code promo et lien vers un site externe.',104,'SPAM','77679bc7-1057-5de5-859d-323807dc0cb7','Hatem Bouzid','OPEN',104,'POST');
/*!40000 ALTER TABLE `reports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `topic_modules`
--

DROP TABLE IF EXISTS `topic_modules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `topic_modules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `decided_at` datetime(6) DEFAULT NULL,
  `decided_by` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `decided_by_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `decision_reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `icon` varchar(16) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `name` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `proposed_by` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `proposed_by_name` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `slug` varchar(70) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('APPROVED','ARCHIVED','PROPOSED','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_topic_modules_slug` (`slug`),
  KEY `idx_topic_modules_status` (`status`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `topic_modules`
--

LOCK TABLES `topic_modules` WRITE;
/*!40000 ALTER TABLE `topic_modules` DISABLE KEYS */;
INSERT INTO `topic_modules` VALUES (1,'2026-09-27 08:00:00.000000','2026-09-28 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Wi-Fi, prises, calme : les cafés où l\'on peut travailler ou réviser des heures.','☕','Cafés pour travailler','c806574e-73b3-5675-a951-0a407096934f','Youssef Mansour','cafes-pour-travailler','APPROVED'),(2,'2026-09-29 08:00:00.000000','2026-09-30 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Lablabi, fricassé, kafteji, brik… les meilleures adresses à petit prix.','🥙','Street food','7e044748-bdee-54ca-82a1-c03808f66c25','Sarra Ben Ali','street-food','APPROVED'),(3,'2026-10-01 08:00:00.000000','2026-10-02 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Plages publiques, criques et coins calmes, de Bizerte à Djerba.','🏖️','Plages','e993e2b3-800d-5bf2-9b35-5f913dd36609','Meriem Jlassi','plages','APPROVED'),(4,'2026-10-03 08:00:00.000000','2026-10-03 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Médinas, musées et sites archéologiques : visites, horaires et conseils.','🏛️','Patrimoine','eb23b38f-cf89-5d05-8150-93399e3a4182','Skander Ben Amor','patrimoine','APPROVED'),(5,'2026-10-07 08:00:00.000000','2026-10-08 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Endroits adaptés aux enfants : espaces, accès poussette, activités.','🧸','Sorties en famille','e1ae2721-8271-5026-b33e-5618f180ad03','Imen Baccar','sorties-en-famille','APPROVED'),(6,'2026-11-13 08:00:00.000000',NULL,NULL,NULL,NULL,'Sentiers, circuits et sorties nature (Zaghouan, Aïn Draham, Kroumirie…).','🥾','Randonnée','c806574e-73b3-5675-a951-0a407096934f','Youssef Mansour','randonnee','PROPOSED'),(7,'2026-10-27 08:00:00.000000','2026-10-28 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','Thème trop large : précisez (souks et artisanat, friperies…) puis proposez à nouveau.','Tout ce qui s\'achète moins cher.','🛍️','Bons plans shopping','c135e1bc-3ccf-530a-946e-7c7922b02cc8','Bilel Ounis','bons-plans-shopping','REJECTED'),(8,'2026-10-09 08:00:00.000000','2026-11-04 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','Période terminée : le module reste consultable dans les publications.','Ftour, shour et soirées pendant le Ramadan 2026.','🌙','Ramadan 2026','25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','Hamza Zouari','ramadan-2026','ARCHIVED');
/*!40000 ALTER TABLE `topic_modules` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'tounsiguide_community'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-21 16:35:38

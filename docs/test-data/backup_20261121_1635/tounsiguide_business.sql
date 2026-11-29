-- MySQL dump 10.13  Distrib 8.4.7, for Win64 (x86_64)
--
-- Host: localhost    Database: tounsiguide_business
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
-- Current Database: `tounsiguide_business`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tounsiguide_business` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tounsiguide_business`;

--
-- Table structure for table `business_audit`
--

DROP TABLE IF EXISTS `business_audit`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `business_audit` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `action` enum('PAGE_UPDATED','POST_HIDDEN','POST_UNHIDDEN','REQUEST_APPROVED','REQUEST_REJECTED','REQUEST_SUBMITTED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `actor_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `actor_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `page_id` bigint DEFAULT NULL,
  `post_id` bigint DEFAULT NULL,
  `reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `request_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_audit_page` (`page_id`),
  KEY `idx_audit_request` (`request_id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `business_audit`
--

LOCK TABLES `business_audit` WRITE;
/*!40000 ALTER TABLE `business_audit` DISABLE KEYS */;
INSERT INTO `business_audit` VALUES (1,'REQUEST_SUBMITTED','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-02 08:00:00.000000',NULL,NULL,NULL,1),(2,'REQUEST_APPROVED','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-11-04 08:00:00.000000',1,NULL,NULL,1),(3,'PAGE_UPDATED','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-04 11:00:00.000000',1,NULL,NULL,NULL),(4,'REQUEST_SUBMITTED','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','2026-10-25 08:00:00.000000',NULL,NULL,NULL,2),(5,'REQUEST_APPROVED','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-10-27 08:00:00.000000',2,NULL,NULL,2),(6,'PAGE_UPDATED','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','2026-10-27 11:00:00.000000',2,NULL,NULL,NULL),(7,'REQUEST_SUBMITTED','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','2026-10-29 08:00:00.000000',NULL,NULL,NULL,3),(8,'REQUEST_APPROVED','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-10-31 08:00:00.000000',3,NULL,NULL,3),(9,'PAGE_UPDATED','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','2026-10-31 11:00:00.000000',3,NULL,NULL,NULL),(10,'REQUEST_SUBMITTED','695d8a96-3ee6-5e67-b3ec-8732c04397d9','Fares Mejri','2026-10-20 08:00:00.000000',NULL,NULL,NULL,4),(11,'REQUEST_APPROVED','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-10-22 08:00:00.000000',4,NULL,NULL,4),(12,'PAGE_UPDATED','695d8a96-3ee6-5e67-b3ec-8732c04397d9','Fares Mejri','2026-10-22 11:00:00.000000',4,NULL,NULL,NULL),(13,'REQUEST_SUBMITTED','2fecb2ce-7dfa-5ac1-89f7-700010966f54','Rim Sassi','2026-11-07 08:00:00.000000',NULL,NULL,NULL,5),(14,'REQUEST_APPROVED','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-11-09 08:00:00.000000',5,NULL,NULL,5),(15,'PAGE_UPDATED','2fecb2ce-7dfa-5ac1-89f7-700010966f54','Rim Sassi','2026-11-09 11:00:00.000000',5,NULL,NULL,NULL),(16,'REQUEST_SUBMITTED','7aedd95b-1e69-5464-b0e5-37c61f2accab','Karim Jaziri','2026-11-14 08:00:00.000000',NULL,NULL,NULL,6),(17,'REQUEST_SUBMITTED','4c1da1bb-7be0-5281-943c-2ddcd68e393e','Anis Belhaj','2026-11-15 08:00:00.000000',NULL,NULL,NULL,7),(18,'REQUEST_SUBMITTED','d30d1fcb-3659-5070-97b2-998f1052d4e3','Nour Gharbi','2026-11-07 08:00:00.000000',NULL,NULL,NULL,8),(19,'REQUEST_REJECTED','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','2026-11-08 08:00:00.000000',NULL,NULL,'Preuve insuffisante : un ancien emploi saisonnier ne donne pas le droit de représenter l\'hôtel. Joignez un mandat de la direction.',8),(20,'POST_HIDDEN','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-11 08:00:00.000000',1,104,'Publicité',NULL),(21,'POST_HIDDEN','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-12 08:00:00.000000',1,105,'Avis sur un autre soir, à vérifier',NULL),(22,'POST_UNHIDDEN','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-13 08:00:00.000000',1,105,NULL,NULL);
/*!40000 ALTER TABLE `business_audit` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `business_page`
--

DROP TABLE IF EXISTS `business_page`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `business_page` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active_location_id` bigint DEFAULT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(2000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(254) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `location_id` bigint NOT NULL,
  `name` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `opening_hours` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `phone` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `request_id` bigint DEFAULT NULL,
  `status` enum('ACTIVE','DELETED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `verified_at` datetime(6) DEFAULT NULL,
  `verified_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `website` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_business_page_active_location` (`active_location_id`),
  KEY `idx_business_page_location` (`location_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `business_page`
--

LOCK TABLES `business_page` WRITE;
/*!40000 ALTER TABLE `business_page` DISABLE KEYS */;
INSERT INTO `business_page` VALUES (1,1,'Rue Hédi Zarrouk, Sidi Bou Saïd','2026-11-04 08:00:00.000000','Café mythique perché sur les falaises de Sidi Bou Saïd depuis 1940. Thé aux pignons, bambalouni et vue panoramique sur le golfe de Tunis.','contact@cafedesdelices.test',1,'Café des Délices','Tous les jours, 8 h – minuit','+216 71 740 000',1,'ACTIVE','2026-11-04 11:00:00.000000','2026-11-04 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','https://cafedesdelices.test'),(2,3,'5-10 Rue Dar El Jeld, Médina de Tunis','2026-10-27 08:00:00.000000','Restaurant gastronomique dans un palais du XVIIIe siècle au cœur de la Médina de Tunis. Cuisine tunisienne traditionnelle.','reservation@dareljeld.test',3,'Dar El Jeld','Lundi – samedi, 12 h – 15 h et 19 h 30 – 23 h','+216 71 560 916',2,'ACTIVE','2026-10-27 11:00:00.000000','2026-10-27 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','https://dareljeld.test'),(3,4,'5 Rue Larbi Zarrouk, La Marsa','2026-10-31 08:00:00.000000','Poissons et fruits de mer face à la mer à La Marsa.',NULL,4,'Restaurant Le Golfe','Tous les jours, 12 h – 23 h','+216 71 748 219',3,'ACTIVE','2026-10-31 11:00:00.000000','2026-10-31 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc',NULL),(4,13,'Erriadh, Djerba','2026-10-22 08:00:00.000000','Maison d\'hôtes de charme à Erriadh, 15 chambres autour de patios traditionnels djerbiens.','bonjour@dardhiafa.test',13,'Hôtel Dar Dhiafa','Réception 24 h/24','+216 75 671 166',4,'ACTIVE','2026-10-22 11:00:00.000000','2026-10-22 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','https://dardhiafa.test'),(5,6,'Souk Ettrouk, Médina de Tunis','2026-11-09 08:00:00.000000','L\'un des plus anciens cafés de la Médina, au-dessus du mausolée de Sidi M\'rabet.',NULL,6,'Café M\'rabet','Tous les jours, 9 h – 19 h',NULL,5,'ACTIVE','2026-11-09 11:00:00.000000','2026-11-09 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc',NULL);
/*!40000 ALTER TABLE `business_page` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `page_member`
--

DROP TABLE IF EXISTS `page_member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `page_member` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `added_at` datetime(6) NOT NULL,
  `page_id` bigint NOT NULL,
  `role` enum('EDITOR','OWNER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_page_member_page_user` (`page_id`,`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `page_member`
--

LOCK TABLES `page_member` WRITE;
/*!40000 ALTER TABLE `page_member` DISABLE KEYS */;
INSERT INTO `page_member` VALUES (1,'2026-11-04 08:00:00.000000',1,'OWNER','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah'),(2,'2026-11-05 08:00:00.000000',1,'EDITOR','8e1def3a-0118-58f5-b30a-a0d610d9a633','Rania Mejdi'),(3,'2026-10-27 08:00:00.000000',2,'OWNER','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi'),(4,'2026-10-31 08:00:00.000000',3,'OWNER','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi'),(5,'2026-11-01 08:00:00.000000',3,'EDITOR','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah'),(6,'2026-10-22 08:00:00.000000',4,'OWNER','695d8a96-3ee6-5e67-b3ec-8732c04397d9','Fares Mejri'),(7,'2026-11-09 08:00:00.000000',5,'OWNER','2fecb2ce-7dfa-5ac1-89f7-700010966f54','Rim Sassi');
/*!40000 ALTER TABLE `page_member` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `verification_request`
--

DROP TABLE IF EXISTS `verification_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `verification_request` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `contact` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `decided_at` datetime(6) DEFAULT NULL,
  `decided_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `decided_by_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `decision_reason` varchar(1000) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `evidence` varchar(2000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `location_id` bigint NOT NULL,
  `page_id` bigint DEFAULT NULL,
  `proposed_name` varchar(120) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `requester_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `requester_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` enum('APPROVED','PENDING','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_request_status` (`status`),
  KEY `idx_request_requester` (`requester_id`),
  KEY `idx_request_location` (`location_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `verification_request`
--

LOCK TABLES `verification_request` WRITE;
/*!40000 ALTER TABLE `verification_request` DISABLE KEYS */;
INSERT INTO `verification_request` VALUES (1,'+216 98 000 001','2026-11-02 08:00:00.000000','2026-11-04 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Je suis le gérant du café depuis 2019. Registre de commerce n° B0123456 ; Facebook officiel géré par moi.',1,1,'Café des Délices','c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','APPROVED'),(2,'ines@dareljeld.test','2026-10-25 08:00:00.000000','2026-10-27 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Directrice de salle, mandat signé par le propriétaire (joint) ; e-mail professionnel @dareljeld.test.',3,2,'Dar El Jeld','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','APPROVED'),(3,NULL,'2026-10-29 08:00:00.000000','2026-10-31 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Associée et gérante (statuts de la société joints).',4,3,'Restaurant Le Golfe','8eed313b-1500-58d3-80ee-d31ddd2a745a','Ines Trabelsi','APPROVED'),(4,'+216 98 000 004','2026-10-20 08:00:00.000000','2026-10-22 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Propriétaire ; licence de l\'Office national du tourisme n° 2021-DJ-045.',13,4,'Hôtel Dar Dhiafa','695d8a96-3ee6-5e67-b3ec-8732c04397d9','Fares Mejri','APPROVED'),(5,'rim.sassi@example.test','2026-11-07 08:00:00.000000','2026-11-09 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide',NULL,'Fille du propriétaire, je gère le café au quotidien (attestation du propriétaire jointe).',6,5,'Café M\'rabet','2fecb2ce-7dfa-5ac1-89f7-700010966f54','Rim Sassi','APPROVED'),(6,'+216 98 000 006','2026-11-14 08:00:00.000000',NULL,NULL,NULL,NULL,'Je gère le café depuis 3 ans, je peux envoyer le registre de commerce et une photo de l\'enseigne.',5,NULL,'Café Saf Saf','7aedd95b-1e69-5464-b0e5-37c61f2accab','Karim Jaziri','PENDING'),(7,'anis@restaurantelali.test','2026-11-15 08:00:00.000000',NULL,NULL,NULL,NULL,'Chef et associé du restaurant ; site officiel restaurantelali.test (page « Équipe »).',7,NULL,'Restaurant El Ali','4c1da1bb-7be0-5281-943c-2ddcd68e393e','Anis Belhaj','PENDING'),(8,NULL,'2026-11-07 08:00:00.000000','2026-11-08 08:00:00.000000','50635ef7-455a-5063-9184-6671eea557bc','Admin TounsiGuide','Preuve insuffisante : un ancien emploi saisonnier ne donne pas le droit de représenter l\'hôtel. Joignez un mandat de la direction.','J\'ai travaillé là-bas l\'été dernier.',22,NULL,'Dar Chraïet','d30d1fcb-3659-5070-97b2-998f1052d4e3','Nour Gharbi','REJECTED');
/*!40000 ALTER TABLE `verification_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wall_visibility_override`
--

DROP TABLE IF EXISTS `wall_visibility_override`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wall_visibility_override` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `actor_id` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `actor_name` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `changed_at` datetime(6) NOT NULL,
  `hidden` bit(1) NOT NULL,
  `page_id` bigint NOT NULL,
  `post_id` bigint NOT NULL,
  `reason` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wall_override_page_post` (`page_id`,`post_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wall_visibility_override`
--

LOCK TABLES `wall_visibility_override` WRITE;
/*!40000 ALTER TABLE `wall_visibility_override` DISABLE KEYS */;
INSERT INTO `wall_visibility_override` VALUES (1,'c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-11 08:00:00.000000',_binary '',1,104,'Publicité'),(2,'c656a0b2-971a-59e5-b43d-48890a65b01f','Mehdi Ben Salah','2026-11-13 08:00:00.000000',_binary '\0',1,105,NULL);
/*!40000 ALTER TABLE `wall_visibility_override` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'tounsiguide_business'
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

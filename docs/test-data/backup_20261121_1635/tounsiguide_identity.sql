-- MySQL dump 10.13  Distrib 8.4.7, for Win64 (x86_64)
--
-- Host: localhost    Database: tounsiguide_identity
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
-- Current Database: `tounsiguide_identity`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `tounsiguide_identity` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `tounsiguide_identity`;

--
-- Table structure for table `refresh_tokens`
--

DROP TABLE IF EXISTS `refresh_tokens`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `refresh_tokens` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  `revoked` bit(1) NOT NULL,
  `token_hash` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_refresh_token_hash` (`token_hash`),
  KEY `idx_refresh_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `refresh_tokens`
--

LOCK TABLES `refresh_tokens` WRITE;
/*!40000 ALTER TABLE `refresh_tokens` DISABLE KEYS */;
INSERT INTO `refresh_tokens` VALUES ('033bd74d-2225-49fc-9ca7-9e37c929009c','2026-11-21 15:26:37.612340','2026-11-28 15:26:37.612340',_binary '\0','5b171b3dc9cdd30942022f5e474800a13fdf9327dda7761f7040d00274a5682b','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('146250ff-a54d-42e8-8a26-b20a42ea2ef2','2026-11-16 09:55:26.727280','2026-11-23 09:55:26.727280',_binary '','53f4c665bc218029fa220a7b323318e40d6d6e5a0e25c87151f6efd5e4c21ce1','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('250f7ce7-111f-42b9-be05-8ae077d8ca82','2026-11-16 10:26:44.594635','2026-11-23 10:26:44.594635',_binary '','9892ffe2265ded1293dfd18cea7b933cec9b062298ffa399db6cf237d53e1cfb','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('287927b2-6f75-4667-99a9-52ad9505f6e9','2026-11-16 10:10:45.389482','2026-11-23 10:10:45.389482',_binary '','25a227b99f697c6fa6d37670f1fc4733d703bcf4bada43bb6514c063fb1699f5','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('2cb869f7-a81b-42c7-b5f0-bceb6eba479d','2026-11-16 10:09:42.967881','2026-11-23 10:09:42.967881',_binary '','763b27a4892bf4c20ddbd360534cdf6bf72f42ae620263448c92e9a3ec970fe1','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('393346c5-160d-41fc-8898-6e84c87f6f6b','2026-11-16 10:10:34.974637','2026-11-23 10:10:34.974637',_binary '','595c7fcd0074976738f03c8a133eada03427237632d758b1eb6ec2b31a190dd5','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('3bae6594-94e0-400c-848f-6e56325b7721','2026-11-17 17:55:44.177253','2026-11-24 17:55:44.177253',_binary '','91faf8cfa93910f20f41637865d69d11253421a79e1c07531e48982ab5a252ca','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('5ad43062-681a-474b-a0ca-859dfb13530d','2026-11-16 09:36:26.870524','2026-11-23 09:36:26.870524',_binary '','00fe962ce0b423ef9dffc59d3717402447cc91f39c9f2ba0cf17c4999543cb71','50635ef7-455a-5063-9184-6671eea557bc'),('7647521b-d89e-464f-b95c-c5bb3fb5a9da','2026-11-16 10:04:50.859219','2026-11-23 10:04:50.859219',_binary '','bbc72ada7b86f8695461e81c5be4364c833730b2231023277a643ce79ce974db','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('87ddacd8-0da3-4738-99b4-37cb154346ac','2026-11-16 10:06:35.944609','2026-11-23 10:06:35.944609',_binary '','8c2fcc94f1d836dff95c35af74bf195baecf3db466e6c89514a2309e6dfba626','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('8f9e509f-4d0d-4656-a128-79bad9930a7c','2026-11-16 09:35:42.525262','2026-11-23 09:35:42.525262',_binary '','a7b9518234d20579298b1b2e62b1f68b394694a408f4c8418edc5c6e9baa3902','50635ef7-455a-5063-9184-6671eea557bc'),('956051a8-01b9-4378-b750-eeb19d376eef','2026-11-17 17:15:49.395509','2026-11-24 17:15:49.395509',_binary '','fb328ce8f9a6ec84401851fe20322452841732dcceb399dd3765e9c972996bce','8eed313b-1500-58d3-80ee-d31ddd2a745a'),('9ac4d359-2cc5-4563-8e58-cd241bcdcc94','2026-11-16 09:32:21.957392','2026-11-23 09:32:21.957392',_binary '','712310bf0100b655830b4cb04a901ad56307ca6c628aacc9b87df833005c7eb6','50635ef7-455a-5063-9184-6671eea557bc'),('b293061f-ae52-4526-bdc0-dc5085554d3f','2026-11-16 09:03:23.692970','2026-11-23 09:03:23.692970',_binary '','044a93c844231f6158fe826302658be55d6cb119fc3ee9ce381081dded40056a','50635ef7-455a-5063-9184-6671eea557bc'),('cbe98a47-d46b-48bb-91ff-8df823b1d6b4','2026-11-16 10:10:17.232409','2026-11-23 10:10:17.232409',_binary '','3d3b80b162637aa875360993ab9c2a5e919a62a58e2759b29a9df74ff1c55dba','50635ef7-455a-5063-9184-6671eea557bc'),('e65b8899-6632-4236-9001-c4e7875940e5','2026-11-16 09:38:49.592843','2026-11-23 09:38:49.592843',_binary '','49ec0aced0878a12194debdf508afbd37819fc60778aedd8b9f4e40aa6d63e2e','8eed313b-1500-58d3-80ee-d31ddd2a745a');
/*!40000 ALTER TABLE `refresh_tokens` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `user_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` enum('ADMIN','BUSINESS_REP','MEMBER') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`user_id`,`role`),
  CONSTRAINT `FKhfh9dx7w3ubf1co1vdev94g3f` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_roles`
--

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES ('0bc4c889-2a06-5fa6-9a50-ea8dee69e237','MEMBER'),('14b0f435-9bcc-5057-8aa5-5c8e247de5c2','MEMBER'),('25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','MEMBER'),('2fecb2ce-7dfa-5ac1-89f7-700010966f54','BUSINESS_REP'),('2fecb2ce-7dfa-5ac1-89f7-700010966f54','MEMBER'),('4c1da1bb-7be0-5281-943c-2ddcd68e393e','MEMBER'),('4c2544ab-c28b-5ca1-beee-fb522eea8eb0','MEMBER'),('50635ef7-455a-5063-9184-6671eea557bc','ADMIN'),('50635ef7-455a-5063-9184-6671eea557bc','MEMBER'),('6804713d-db1b-57c6-bef2-15aa8628c1d1','MEMBER'),('695d8a96-3ee6-5e67-b3ec-8732c04397d9','BUSINESS_REP'),('695d8a96-3ee6-5e67-b3ec-8732c04397d9','MEMBER'),('77679bc7-1057-5de5-859d-323807dc0cb7','MEMBER'),('7aedd95b-1e69-5464-b0e5-37c61f2accab','MEMBER'),('7b207fde-49c1-5c2e-bb50-f76c97beee4b','MEMBER'),('7e044748-bdee-54ca-82a1-c03808f66c25','MEMBER'),('84e86cfa-67f6-54ec-a85b-d83c48b39624','MEMBER'),('8e1def3a-0118-58f5-b30a-a0d610d9a633','MEMBER'),('8eed313b-1500-58d3-80ee-d31ddd2a745a','BUSINESS_REP'),('8eed313b-1500-58d3-80ee-d31ddd2a745a','MEMBER'),('91cf68ba-3f56-589d-9b6b-32f28ee5b7cb','MEMBER'),('9977b167-bfd1-5ced-8dc8-ca3b988ead7b','MEMBER'),('9f6553b0-0e96-5306-9642-d995b9f79ade','MEMBER'),('a4e46966-9430-5829-a923-acf63994d81a','MEMBER'),('afae1eab-0abe-532d-9d60-b2d3f00b07d4','MEMBER'),('b812006c-1643-54fe-8e19-727f903487b6','MEMBER'),('c135e1bc-3ccf-530a-946e-7c7922b02cc8','MEMBER'),('c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','ADMIN'),('c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','MEMBER'),('c656a0b2-971a-59e5-b43d-48890a65b01f','BUSINESS_REP'),('c656a0b2-971a-59e5-b43d-48890a65b01f','MEMBER'),('c7d65f77-08b8-54ef-9f5b-81c9b853bbf6','MEMBER'),('c806574e-73b3-5675-a951-0a407096934f','MEMBER'),('cd7603bc-93fb-564c-8960-5988dd0ff8c5','MEMBER'),('d30d1fcb-3659-5070-97b2-998f1052d4e3','MEMBER'),('d31ba521-1a11-5620-b5c1-9e959457b037','MEMBER'),('d33b629a-adf7-5379-ab39-0b2a131d673c','MEMBER'),('e1ae2721-8271-5026-b33e-5618f180ad03','MEMBER'),('e4cd7080-535c-50b6-9dcf-d4a6d60828db','MEMBER'),('e84e2181-4890-5ff8-b0b1-57afbf6df415','MEMBER'),('e993e2b3-800d-5bf2-9b35-5f913dd36609','MEMBER'),('eb23b38f-cf89-5d05-8150-93399e3a4182','MEMBER'),('f800ae45-6c75-5184-8c06-6d5098823af9','MEMBER'),('f9d57666-0c4b-5dd7-a27f-014e445e888c','MEMBER'),('fc9f6f21-4113-5bd0-a4af-e5145a583af1','MEMBER');
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `display_name` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `enabled` bit(1) NOT NULL,
  `password_hash` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES ('0bc4c889-2a06-5fa6-9a50-ea8dee69e237','2026-10-10 08:00:00.000000','Seif Eddine Mzali','seif@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('14b0f435-9bcc-5057-8aa5-5c8e247de5c2','2026-10-11 08:00:00.000000','Hiba Sfar','hiba@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('25ed2d25-0299-5197-a9c2-0c94d6d8ac8c','2026-09-30 08:00:00.000000','Hamza Zouari','hamza@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('2fecb2ce-7dfa-5ac1-89f7-700010966f54','2026-09-15 08:00:00.000000','Rim Sassi','rim@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('4c1da1bb-7be0-5281-943c-2ddcd68e393e','2026-10-12 08:00:00.000000','Anis Belhaj','anis@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('4c2544ab-c28b-5ca1-beee-fb522eea8eb0','2026-10-06 08:00:00.000000','Mohamed Aziz Rekik','aziz@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('50635ef7-455a-5063-9184-6671eea557bc','2026-08-18 08:00:00.000000','Admin TounsiGuide','admin@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('6804713d-db1b-57c6-bef2-15aa8628c1d1','2026-09-25 08:00:00.000000','Chaima Jendoubi','chaima@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('695d8a96-3ee6-5e67-b3ec-8732c04397d9','2026-09-13 08:00:00.000000','Fares Mejri','fares@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('77679bc7-1057-5de5-859d-323807dc0cb7','2026-09-11 08:00:00.000000','Hatem Bouzid','hatem@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('7aedd95b-1e69-5464-b0e5-37c61f2accab','2026-10-07 08:00:00.000000','Karim Jaziri','karim@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('7b207fde-49c1-5c2e-bb50-f76c97beee4b','2026-09-22 08:00:00.000000','Yasmine Feki','yasmine@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('7e044748-bdee-54ca-82a1-c03808f66c25','2026-08-28 08:00:00.000000','Sarra Ben Ali','sarra@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('84e86cfa-67f6-54ec-a85b-d83c48b39624','2026-09-27 08:00:00.000000','Walid Kefi','walid@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('8e1def3a-0118-58f5-b30a-a0d610d9a633','2026-09-24 08:00:00.000000','Rania Mejdi','rania@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('8eed313b-1500-58d3-80ee-d31ddd2a745a','2026-09-09 08:00:00.000000','Ines Trabelsi','ines@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('91cf68ba-3f56-589d-9b6b-32f28ee5b7cb','2026-10-12 08:00:00.000000','Tarek Bahri','tarek@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('9977b167-bfd1-5ced-8dc8-ca3b988ead7b','2026-10-08 08:00:00.000000','Nizar Hadded','nizar@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('9f6553b0-0e96-5306-9642-d995b9f79ade','2026-09-19 08:00:00.000000','Aymen Khelifi','aymen@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('a4e46966-9430-5829-a923-acf63994d81a','2026-09-27 08:00:00.000000','Mariem Bouaziz','mariem@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('afae1eab-0abe-532d-9d60-b2d3f00b07d4','2026-10-04 08:00:00.000000','Wassim Chebbi','wassim@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('b812006c-1643-54fe-8e19-727f903487b6','2026-11-15 08:00:00.000000','Lina Chaabane','lina@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('c135e1bc-3ccf-530a-946e-7c7922b02cc8','2026-09-23 08:00:00.000000','Bilel Ounis','bilel@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('c49850fe-26b3-53f2-9c7d-d1b6a2fd09b2','2026-08-23 08:00:00.000000','Salma Ayari','moderatrice@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('c656a0b2-971a-59e5-b43d-48890a65b01f','2026-09-07 08:00:00.000000','Mehdi Ben Salah','mehdi@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('c7d65f77-08b8-54ef-9f5b-81c9b853bbf6','2026-10-07 08:00:00.000000','Asma Guesmi','asma@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('c806574e-73b3-5675-a951-0a407096934f','2026-09-02 08:00:00.000000','Youssef Mansour','youssef@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('cd7603bc-93fb-564c-8960-5988dd0ff8c5','2026-10-05 08:00:00.000000','Dorra Ellouze','dorra@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('d30d1fcb-3659-5070-97b2-998f1052d4e3','2026-10-02 08:00:00.000000','Nour Gharbi','nour@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('d31ba521-1a11-5620-b5c1-9e959457b037','2026-10-03 08:00:00.000000','Sirine Ladhari','sirine@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('d33b629a-adf7-5379-ab39-0b2a131d673c','2026-09-29 08:00:00.000000','Eya Mabrouk','eya@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('e1ae2721-8271-5026-b33e-5618f180ad03','2026-10-01 08:00:00.000000','Imen Baccar','imen@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('e4cd7080-535c-50b6-9dcf-d4a6d60828db','2026-09-05 08:00:00.000000','Amira Hamdi','amira@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('e84e2181-4890-5ff8-b0b1-57afbf6df415','2026-09-28 08:00:00.000000','Achraf Hammami','achraf@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('e993e2b3-800d-5bf2-9b35-5f913dd36609','2026-09-20 08:00:00.000000','Meriem Jlassi','meriem@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('eb23b38f-cf89-5d05-8150-93399e3a4182','2026-09-26 08:00:00.000000','Skander Ben Amor','skander@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('f800ae45-6c75-5184-8c06-6d5098823af9','2026-10-09 08:00:00.000000','Olfa Karoui','olfa@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('f9d57666-0c4b-5dd7-a27f-014e445e888c','2026-09-21 08:00:00.000000','Oussama Dridi','oussama@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52'),('fc9f6f21-4113-5bd0-a4af-e5145a583af1','2026-10-02 08:00:00.000000','Ghassen Toumi','ghassen@tounsiguide.test',_binary '','$2a$10$3v.2ET0qMr9DvfL/FhOylO1tJ9joptKUbsfWm83kzqrGWp4fiVk52');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'tounsiguide_identity'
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

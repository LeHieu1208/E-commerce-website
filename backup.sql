-- MySQL dump 10.13  Distrib 8.0.41, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: thuongmaidientu
-- ------------------------------------------------------
-- Server version	9.2.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `banners`
--

DROP TABLE IF EXISTS `banners`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `banners` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `image_url` varchar(500) NOT NULL,
  `link` varchar(255) NOT NULL,
  `title` varchar(150) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `banners`
--

LOCK TABLES `banners` WRITE;
/*!40000 ALTER TABLE `banners` DISABLE KEYS */;
INSERT INTO `banners` VALUES (1,'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=1200&q=80','/products?categoryId=1','Sale Laptop giảm đến 20%'),(2,'https://images.unsplash.com/photo-1592286927505-1def25115558?w=1200&q=80','/products?categoryId=2','Điện thoại flagship giá tốt');
/*!40000 ALTER TABLE `banners` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `quantity` int NOT NULL,
  `cart_id` bigint DEFAULT NULL,
  `product_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cart_product` (`cart_id`,`product_id`),
  KEY `FK1re40cjegsfvw58xrkdp6bac6` (`product_id`),
  CONSTRAINT `FK1re40cjegsfvw58xrkdp6bac6` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `FKpcttvuq4mxppo8sxggjtn5i2c` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=58 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
INSERT INTO `cart_items` VALUES (5,1,2,1),(19,1,2,2),(21,1,3,2),(22,1,3,1),(23,1,4,6),(24,1,6,9),(31,1,8,13),(36,1,12,18),(38,1,14,20),(40,1,16,21),(41,1,17,22),(42,1,17,23),(43,2,18,24),(44,1,19,25),(46,1,21,27),(47,1,22,28),(51,1,26,32),(52,1,26,33),(53,1,27,35),(54,1,27,36),(56,1,28,38),(57,1,29,39);
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `carts`
--

DROP TABLE IF EXISTS `carts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK64t7ox312pqal3p7fg9o503c2` (`user_id`),
  CONSTRAINT `FKb5o626f86h46m4s7ms6ginnop` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carts`
--

LOCK TABLES `carts` WRITE;
/*!40000 ALTER TABLE `carts` DISABLE KEYS */;
INSERT INTO `carts` VALUES (1,1),(2,2),(3,5),(4,6),(6,7),(8,8),(9,9),(10,10),(11,11),(12,12),(13,13),(14,14),(15,15),(16,16),(17,17),(18,18),(19,19),(20,20),(21,21),(22,22),(23,23),(24,24),(25,25),(26,26),(27,27),(28,28),(29,29);
/*!40000 ALTER TABLE `carts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) DEFAULT NULL,
  `icon` varchar(50) DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,NULL,NULL,'Laptop'),(2,NULL,NULL,'Điện thoại'),(3,NULL,NULL,'Ipad'),(10,NULL,NULL,'DM voucher d8ffd361-8ada-4e38-810f-93b5d8d32ff6'),(11,NULL,NULL,'DM voucher d43cb28e-12c9-43a7-bef8-30902ec072e9'),(12,NULL,NULL,'DM voucher bc9ae375-7356-424e-bda0-17f6dbad67e0'),(13,NULL,NULL,'DM voucher be0d8e66-7b5d-459b-b218-64eea996e41f'),(14,NULL,NULL,'DM voucher dbf4e83a-d775-40e5-a8f7-e6d473e98fc2'),(15,NULL,NULL,'DM voucher 3cae41ac-7432-4647-ad93-990574dd4672'),(16,NULL,NULL,'DM voucher 1065ec2f-2085-4135-8b34-4457cebf95e5'),(17,NULL,NULL,'DM voucher 8c5453c9-62cc-44a7-ac72-e4ff6b161583'),(18,NULL,NULL,'DM voucher 64fc4181-9a7e-41b7-9e41-5ef2a88b0253'),(19,NULL,NULL,'DM voucher 6d7c8b72-da96-4504-a359-ecb0b0f89fcf'),(20,NULL,NULL,'DM voucher bb77706d-8682-4e7d-8680-0f63745bd44e'),(21,NULL,NULL,'DM voucher c9fa52ea-a382-48df-a8c9-a183594fb48c'),(22,NULL,NULL,'DM voucher ada69b05-fceb-45b8-be3f-2b3fd711e468'),(23,NULL,NULL,'DM voucher 4acafded-b361-4eb2-ba39-a8404ad96cd3'),(24,NULL,NULL,'DM voucher a8822d88-9445-4c12-83ef-529041ad58fc'),(25,NULL,NULL,'DM voucher fe60565c-0203-41f0-a635-2f1393ff7ccf'),(26,NULL,NULL,'DM voucher edee1446-daf1-4522-b251-5d3eb6ba692b'),(27,NULL,NULL,'DM voucher b042037a-7cc2-4248-8484-7b6c3e889e57'),(28,NULL,NULL,'DM voucher ae4f6a38-82d9-4567-8bdf-029fe0e718e0'),(29,NULL,NULL,'DM voucher 7cbe9842-8b88-46d2-a8d7-f9f4cdc3cb04'),(30,NULL,NULL,'DM voucher 9218fb61-8d92-473a-bf18-17e8660da307');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `price` decimal(12,2) NOT NULL,
  `quantity` int NOT NULL,
  `order_id` bigint DEFAULT NULL,
  `product_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKbioxgbv59vetrxe0ejfubep1w` (`order_id`),
  KEY `FKocimc7dtr037rh4ls4l95nlfi` (`product_id`),
  CONSTRAINT `FKbioxgbv59vetrxe0ejfubep1w` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `FKocimc7dtr037rh4ls4l95nlfi` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1000000.00,1,1,14),(2,1000000.00,1,2,15),(3,1000000.00,1,3,16),(4,1000000.00,1,4,17),(5,1000000.00,2,5,19),(6,1000000.00,1,6,20),(7,1000000.00,1,7,26),(8,1000000.00,1,8,29),(9,1000000.00,1,9,30),(10,1000000.00,1,10,31),(11,1000000.00,1,11,37);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) NOT NULL,
  `admin_note` text,
  `cancel_reason` varchar(255) DEFAULT NULL,
  `cancelled_at` datetime(6) DEFAULT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `confirmed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `discount_amount` decimal(12,2) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `items_subtotal` decimal(12,2) NOT NULL,
  `lat` double DEFAULT NULL,
  `lng` double DEFAULT NULL,
  `note` text,
  `order_code` varchar(20) NOT NULL,
  `paid` bit(1) NOT NULL,
  `paid_at` datetime(6) DEFAULT NULL,
  `payment_method` varchar(20) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `shipped_at` datetime(6) DEFAULT NULL,
  `shipping_fee` decimal(12,2) NOT NULL,
  `status` varchar(30) NOT NULL,
  `total_amount` decimal(12,2) NOT NULL,
  `tracking_code` varchar(100) DEFAULT NULL,
  `transaction_ref` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  `voucher_code` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdhk2umg8ijjkg4njg6891trit` (`order_code`),
  UNIQUE KEY `UKnllyjgu84r34me8gvummx7ldq` (`transaction_ref`),
  KEY `FK32ql8ubntj5uh44ph9659tiih` (`user_id`),
  CONSTRAINT `FK32ql8ubntj5uh44ph9659tiih` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:27.315039',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172027252',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:27.315039',9,'VCNRXDWJ8A'),(2,'Hà Nội',NULL,'Đổi ý','2026-11-24 17:20:28.271060',NULL,NULL,'2026-11-24 17:20:28.102325',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172028375',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'DA_HUY',950000.00,NULL,NULL,'2026-11-24 17:20:28.296125',10,'VCM9PB6LAL'),(3,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:28.355858',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172028872',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:28.355858',10,'VCM9PB6LAL'),(4,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:28.486336',0.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172028440',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',1000000.00,NULL,NULL,'2026-11-24 17:20:28.486336',11,NULL),(5,'Hà Nội',NULL,'Khách đổi ý','2026-11-24 17:20:28.815539',NULL,NULL,'2026-11-24 17:20:28.775394',150000.00,'Người nhận',2000000.00,NULL,NULL,NULL,'DH261124172028667',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'DA_HUY',1850000.00,NULL,NULL,'2026-11-24 17:20:28.829547',13,'VCNTK2CCXN'),(6,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:28.990861',0.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172028690',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',1000000.00,NULL,NULL,'2026-11-24 17:20:28.990861',15,NULL),(7,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:29.736386',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172029496',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:29.736386',20,'VCU99US6RF'),(8,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:29.767001',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172029681',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:29.767001',23,'VCU99US6RF'),(9,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:29.967045',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172029390',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:29.967045',24,'VCZFMG4MKL'),(10,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:30.057878',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172030596',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:30.057878',25,'VCZFMG4MKL'),(11,'Hà Nội',NULL,NULL,NULL,NULL,NULL,'2026-11-24 17:20:30.455809',50000.00,'Người nhận',1000000.00,NULL,NULL,NULL,'DH261124172030450',_binary '\0',NULL,'COD','0900000000',NULL,0.00,'CHO_XAC_NHAN',950000.00,NULL,NULL,'2026-11-24 17:20:30.455809',28,'VCTKGDKDVF');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_reviews`
--

DROP TABLE IF EXISTS `product_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_reviews` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `rating` int NOT NULL,
  `product_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKi8pvlswx9d9ul91orv429gxf` (`product_id`,`user_id`),
  KEY `FK58i39bhws2hss3tbcvdmrm60f` (`user_id`),
  CONSTRAINT `FK35kxxqe2g9r4mww80w9e3tnw9` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `FK58i39bhws2hss3tbcvdmrm60f` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_reviews`
--

LOCK TABLES `product_reviews` WRITE;
/*!40000 ALTER TABLE `product_reviews` DISABLE KEYS */;
/*!40000 ALTER TABLE `product_reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `description` text,
  `discount_percent` int DEFAULT NULL,
  `icon` varchar(50) DEFAULT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `old_price` decimal(12,2) DEFAULT NULL,
  `price` decimal(12,2) NOT NULL,
  `rating` double DEFAULT NULL,
  `review_count` int DEFAULT NULL,
  `stock_quantity` int DEFAULT NULL,
  `category_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKog2rp4qthbtt2lfyhfo32lsw9` (`category_id`),
  CONSTRAINT `FKog2rp4qthbtt2lfyhfo32lsw9` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'Laptop Apple M3 16GB 512GB',10,NULL,'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTE9u-Gq_nfvMxAzx7BUbEUF37VF5Pn-jJqKPVrmcEAgA&s=10','Laptop Apple M3 16GB 512GB hhhh',NULL,45000000.00,5,1,20,1),(2,'Smartphone Apple 256GB Titanium',10,NULL,'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTQLhPZXNVD_XD9lAwwRA_TAAuDNndpAiIi_xyCyCat-A&s=10','Smartphone Apple 256GB Titanium',NULL,30000000.00,4.3,6,15,2),(6,NULL,NULL,NULL,NULL,'Laptop A',NULL,20000000.00,NULL,NULL,10,NULL),(9,NULL,NULL,NULL,NULL,'Laptop A',NULL,20000000.00,NULL,NULL,10,NULL),(13,NULL,0,NULL,NULL,'SP voucher 59d25647-32d0-4af9-8d5f-c92315d31ba4',NULL,1000000.00,NULL,NULL,5,10),(14,NULL,0,NULL,NULL,'SP voucher ff57e99a-358e-44b4-9f3e-0e4ecc6c4abc',NULL,1000000.00,NULL,NULL,4,11),(15,NULL,0,NULL,NULL,'SP voucher 6d1e187f-de8b-4d9b-994c-47ff48e29f79',NULL,1000000.00,NULL,NULL,5,12),(16,NULL,0,NULL,NULL,'SP voucher a37df777-64ae-4684-b244-fb112d138e09',NULL,1000000.00,NULL,NULL,4,13),(17,NULL,0,NULL,NULL,'SP voucher 0602bf33-cb34-41b5-896d-755b6e3b9527',NULL,1000000.00,NULL,NULL,4,14),(18,NULL,0,NULL,NULL,'SP voucher 533ee249-3bce-4fb9-9753-fc3288a6b457',NULL,1000000.00,NULL,NULL,5,15),(19,NULL,0,NULL,NULL,'SP voucher 3ca86c10-b60e-425e-9b24-d137c4af533d',NULL,1000000.00,NULL,NULL,5,16),(20,NULL,0,NULL,NULL,'SP voucher 23d7aae1-0b83-4a43-8482-99adbf555155',NULL,1000000.00,NULL,NULL,0,17),(21,NULL,0,NULL,NULL,'SP voucher 192d604b-c8dc-4f96-92a7-848d0c5d937f',NULL,1000000.00,NULL,NULL,5,18),(22,NULL,0,NULL,NULL,'SP voucher cf8bb914-b908-407a-b2e2-80b9a93e0a05',NULL,1000000.00,NULL,NULL,5,19),(23,NULL,0,NULL,NULL,'SP voucher 7d995ce5-7662-414a-b716-35ef0d65b36e',NULL,500000.00,NULL,NULL,5,20),(24,NULL,0,NULL,NULL,'SP voucher 7a569eaf-650f-4ae4-b63c-7630c175f22e',NULL,1000000.00,NULL,NULL,5,21),(25,NULL,0,NULL,NULL,'SP voucher d71bac3e-0f00-4ad5-a2ef-632a0364d2c4',NULL,1000000.00,NULL,NULL,5,22),(26,NULL,0,NULL,NULL,'SP voucher 9c9aa3e6-5446-48db-8a73-59c230dd9de8',NULL,1000000.00,NULL,NULL,4,22),(27,NULL,0,NULL,NULL,'SP voucher 2dd0db2a-8ecc-4b39-9a3a-be1a8f12fc6d',NULL,1000000.00,NULL,NULL,5,22),(28,NULL,0,NULL,NULL,'SP voucher a5100734-3192-499c-9cc1-42a6128fd31e',NULL,1000000.00,NULL,NULL,5,22),(29,NULL,0,NULL,NULL,'SP voucher 0cfe90e4-cd4a-41d4-96fb-70a2c878b043',NULL,1000000.00,NULL,NULL,4,22),(30,NULL,0,NULL,NULL,'SP voucher 3b2e4a54-e90f-4318-b2ad-f6f273629b60',NULL,1000000.00,NULL,NULL,4,23),(31,NULL,0,NULL,NULL,'SP voucher 0b2bf53b-4a3c-4d2c-b2f0-ac9e91216c0a',NULL,1000000.00,NULL,NULL,4,24),(32,NULL,0,NULL,NULL,'SP voucher ac2a82d6-e8ea-4580-95cd-5824cd82b5b3',NULL,1000000.00,NULL,NULL,5,25),(33,NULL,0,NULL,NULL,'SP voucher 01f5e7fc-1083-46fc-8ab4-f79ee82774bf',NULL,500000.00,NULL,NULL,5,25),(34,NULL,0,NULL,NULL,'SP voucher 0c2e413b-272d-4897-8a3c-fdab13f1004f',NULL,100000.00,NULL,NULL,5,25),(35,NULL,0,NULL,NULL,'SP voucher 4ea9d363-d236-43db-abd4-08a06b9cc117',NULL,1000000.00,NULL,NULL,5,26),(36,NULL,0,NULL,NULL,'SP voucher aba298a9-4f56-4eaf-9f8f-3424ae1411ba',NULL,500000.00,NULL,NULL,5,27),(37,NULL,0,NULL,NULL,'SP voucher f95d51df-b8d8-4825-9d97-c2b047210538',NULL,1000000.00,NULL,NULL,4,28),(38,NULL,0,NULL,NULL,'SP voucher 10756b29-b845-4c6d-abcf-d4e4059436a2',NULL,1000000.00,NULL,NULL,5,29),(39,NULL,0,NULL,NULL,'SP voucher b8d23cd2-f418-4f70-aa53-713f707646d0',NULL,1000000.00,NULL,NULL,5,30);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `full_name` varchar(100) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `role` varchar(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,NULL,'2026-08-28 22:39:32.423309','admin@gmail.com','admin','$2a$10$r2KkhNFW2EGWDoOS8F7kfe7mP0fMF8lgtvy5yvJ8Dp2YLmTVEdWsS',NULL,'ROLE_ADMIN'),(2,NULL,'2026-08-28 22:39:32.426306','user@gmail.com','user','$2a$10$oGfNTAEYkOlELWofW//T7eAG4ju68rcwqR4pVwGwLwFrWxgWmSmX.',NULL,'ROLE_USER'),(3,NULL,'2026-09-14 21:39:44.317239','20223698@eaut.edu.vn','Lê Trung Hiếu','$2a$10$aJy//r.bzAJkDQbDxTjXYu2XhSRQnjw8ogZToHoTBInYp7n0MZ8we',NULL,'ROLE_USER'),(4,NULL,'2026-09-14 22:56:37.084943','hello123@gmail.com','hahdhsa','$2a$10$D2xLaBhfGP7C1vLyHiUaK.FXb5eAkcn7Q58xiefj9jCiG4fmFx5bW',NULL,'ROLE_USER'),(5,NULL,'2026-09-15 19:35:41.868521','user123@gmail.com','Le trung hieu','$2a$10$UCfDuWrHpP6TGD0Vv/KOl.UWY5.rS59m5nvxnquG99aC.mJr1VMWC',NULL,'ROLE_USER'),(6,NULL,'2026-09-30 14:14:20.302871','carttest-2099c990-7af3-4afc-9546-223ece639dfc@example.com','Test User','123456',NULL,'ROLE_USER'),(7,NULL,'2026-09-30 21:11:02.521029','carttest-86dd1e4e-f7fb-4e34-b227-cb0b19d8001d@example.com','Test User','123456',NULL,'ROLE_USER'),(8,NULL,'2026-11-24 17:20:26.370813','voucher-a99e0013-04ef-4d63-867e-b1fb8dbd191a@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(9,NULL,'2026-11-24 17:20:27.017200','voucher-87ece953-aa0d-4f32-b37a-997adbfab6aa@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(10,NULL,'2026-11-24 17:20:27.989944','voucher-3c4dc097-5378-411e-955f-5eaf1f20120a@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(11,NULL,'2026-11-24 17:20:28.409056','voucher-f39156d9-c57c-4821-b5c3-eae582bb0f34@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(12,NULL,'2026-11-24 17:20:28.527985','voucher-96bccd44-15ea-4f07-8470-5e35eb92de84@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(13,NULL,'2026-11-24 17:20:28.680065','voucher-78e9d48c-5b93-4dbf-8b22-e89a905ef3cf@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(14,NULL,'2026-11-24 17:20:28.874937','voucher-f57a31ab-7af5-4df2-84c8-33d94f76e465@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(15,NULL,'2026-11-24 17:20:28.937170','voucher-794596be-581e-4f81-babb-96a2bbcf003b@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(16,NULL,'2026-11-24 17:20:29.074058','voucher-1d1dda75-ee42-42c5-8d87-3981b892eb51@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(17,NULL,'2026-11-24 17:20:29.249964','voucher-b5a060d8-395b-4cdb-afd9-24371390f68c@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(18,NULL,'2026-11-24 17:20:29.443130','voucher-a81c8dc4-b594-47a9-a581-34bef2d84c07@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(19,NULL,'2026-11-24 17:20:29.541954','voucher-992a64d4-4aad-4f01-a151-02d44d2a146f@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(20,NULL,'2026-11-24 17:20:29.573173','voucher-686b83c3-899f-4dfd-b423-e4f4a7435a78@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(21,NULL,'2026-11-24 17:20:29.603727','voucher-4e099cb7-bdf3-4fc0-a4ff-50fcb06a43f2@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(22,NULL,'2026-11-24 17:20:29.632766','voucher-325bc058-8118-438d-bd50-f89870cf49ed@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(23,NULL,'2026-11-24 17:20:29.662139','voucher-82309866-5948-489b-9114-d2e1b5600c9c@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(24,NULL,'2026-11-24 17:20:29.877465','voucher-4a434c9b-d13d-409d-8c29-30b05ad5650f@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(25,NULL,'2026-11-24 17:20:29.884478','voucher-da6a9957-2f3d-4599-b51a-c641ef91644b@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(26,NULL,'2026-11-24 17:20:30.104039','voucher-ca151347-fca4-480b-937d-b2ef9b40c537@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(27,NULL,'2026-11-24 17:20:30.267143','voucher-f32b7906-3da2-492f-aa1d-9ca3e2d91fb4@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(28,NULL,'2026-11-24 17:20:30.378521','voucher-7b055bc0-001f-4bef-9473-77be89f4302f@example.com','Voucher Test','123456',NULL,'ROLE_USER'),(29,NULL,'2026-11-24 17:20:30.651532','voucher-1d8f0d8d-d31d-43bd-8c0a-3b4482ea900e@example.com','Voucher Test','123456',NULL,'ROLE_USER');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `voucher_categories`
--

DROP TABLE IF EXISTS `voucher_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `voucher_categories` (
  `voucher_id` bigint NOT NULL,
  `category_id` bigint DEFAULT NULL,
  UNIQUE KEY `UKbk94olqvggd96hqxxkjhrshcp` (`voucher_id`,`category_id`),
  CONSTRAINT `FK7xqf5r4fks34u2p6ev3lvn0xl` FOREIGN KEY (`voucher_id`) REFERENCES `vouchers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `voucher_categories`
--

LOCK TABLES `voucher_categories` WRITE;
/*!40000 ALTER TABLE `voucher_categories` DISABLE KEYS */;
INSERT INTO `voucher_categories` VALUES (11,20),(12,20),(19,27);
/*!40000 ALTER TABLE `voucher_categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `voucher_products`
--

DROP TABLE IF EXISTS `voucher_products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `voucher_products` (
  `voucher_id` bigint NOT NULL,
  `product_id` bigint DEFAULT NULL,
  UNIQUE KEY `UKnpcghwv1ijq4460g1glmtpgyj` (`voucher_id`,`product_id`),
  CONSTRAINT `FKnnuryb7j97j3tygj31618swx1` FOREIGN KEY (`voucher_id`) REFERENCES `vouchers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `voucher_products`
--

LOCK TABLES `voucher_products` WRITE;
/*!40000 ALTER TABLE `voucher_products` DISABLE KEYS */;
INSERT INTO `voucher_products` VALUES (17,32),(18,34);
/*!40000 ALTER TABLE `voucher_products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vouchers`
--

DROP TABLE IF EXISTS `vouchers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vouchers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `active` bit(1) NOT NULL,
  `code` varchar(50) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `discount_type` varchar(10) NOT NULL,
  `discount_value` decimal(12,2) NOT NULL,
  `end_at` datetime(6) DEFAULT NULL,
  `max_discount_amount` decimal(12,2) DEFAULT NULL,
  `min_order_amount` decimal(12,2) DEFAULT NULL,
  `start_at` datetime(6) DEFAULT NULL,
  `usage_limit` int DEFAULT NULL,
  `used_count` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK30ftp2biebbvpik8e49wlmady` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vouchers`
--

LOCK TABLES `vouchers` WRITE;
/*!40000 ALTER TABLE `vouchers` DISABLE KEYS */;
INSERT INTO `vouchers` VALUES (1,_binary '','VCFZKSRXTP','2026-11-24 17:20:26.935573','Voucher test 983c8f24-14a9-4faf-bc74-42dc5ac701ac','PERCENT',10.00,NULL,NULL,NULL,NULL,NULL,0),(2,_binary '','VCEEBZG4G8','2026-11-24 17:20:26.961185','Voucher test d2d467d3-e72b-41f9-895c-b3c9817fb656','FIXED',50000.00,NULL,NULL,1500000.00,NULL,NULL,0),(3,_binary '','VCRDPYYND2','2026-11-24 17:20:26.975726','Voucher test 644179f5-6b76-47de-853f-522ddd0266bc','FIXED',50000.00,'2026-11-23 17:20:26.906449',NULL,NULL,'2026-11-14 17:20:26.906449',NULL,0),(4,_binary '','VCYYNBA7K2','2026-11-24 17:20:26.992109','Voucher test aca8d644-811a-484a-a991-c21bfc48678f','FIXED',50000.00,'2026-11-29 17:20:26.906449',NULL,NULL,'2026-11-25 17:20:26.906449',NULL,0),(5,_binary '','VCNRXDWJ8A','2026-11-24 17:20:27.005658','Voucher test d8971662-5636-491b-83f3-a25db5bf82a3','FIXED',50000.00,NULL,NULL,NULL,NULL,1,1),(6,_binary '','VCM9PB6LAL','2026-11-24 17:20:28.002483','Voucher test c487a38d-72ab-4b2d-84dd-84c5b6dadc46','FIXED',50000.00,NULL,NULL,NULL,NULL,NULL,1),(7,_binary '\0','VCFCX6BD99','2026-11-24 17:20:28.588734','Đã tắt','FIXED',50000.00,NULL,NULL,NULL,NULL,NULL,0),(8,_binary '','VCNTK2CCXN','2026-11-24 17:20:28.726205','Voucher test 3b4e2f2d-4a59-4023-bd05-f8ea51c7c3f0','PERCENT',10.00,NULL,150000.00,NULL,NULL,10,0),(9,_binary '','VCGSZH7NG6','2026-11-24 17:20:28.928132','Voucher test fcc2319d-d88a-4b21-94f9-b24fbb8ea96f','FIXED',50000.00,NULL,NULL,NULL,NULL,5,0),(10,_binary '','VCDG9D3X5E','2026-11-24 17:20:29.117193','Voucher test 686fface-5e65-42a2-8a88-a9c781cfe8cc','PERCENT',10.00,'2026-12-31 23:59:00.000000',NULL,NULL,'2026-12-01 00:00:00.000000',NULL,0),(11,_binary '','VCY6KXUJKP','2026-11-24 17:20:29.325717','Voucher test 32a76b91-7a97-4bd7-954d-05e56123fccf','FIXED',20000.00,NULL,NULL,600000.00,NULL,NULL,0),(12,_binary '','VCB7GLG4A7','2026-11-24 17:20:29.367891','Voucher test 748635d5-d913-4714-9a79-160067b98c4a','FIXED',20000.00,NULL,NULL,400000.00,NULL,NULL,0),(13,_binary '','VCU99US6RF','2026-11-24 17:20:29.527890','Voucher test 28fcbd1e-f65e-4a3b-a019-7ffad1055fb5','FIXED',50000.00,NULL,NULL,NULL,NULL,2,2),(14,_binary '','VCRYL56WSN','2026-11-24 17:20:29.839790','Voucher test e02c135e-0b57-41a1-a681-8e5047dae10d','FIXED',10000.00,NULL,NULL,NULL,NULL,NULL,0),(15,_binary '','VC83C2HF7L','2026-11-24 17:20:29.850320','Voucher test e0c59c65-5739-4c9f-a056-27d5272f0f8b','FIXED',10000.00,NULL,NULL,NULL,NULL,NULL,0),(16,_binary '','VCZFMG4MKL','2026-11-24 17:20:29.869950','Voucher test 15f6fb03-ada9-4985-877e-d88be71a705e','FIXED',50000.00,NULL,NULL,NULL,NULL,5,2),(17,_binary '','VCP5UK8899','2026-11-24 17:20:30.174298','Voucher test 480883bc-47ac-4b7b-924b-c206156be4f2','PERCENT',10.00,NULL,NULL,NULL,NULL,NULL,0),(18,_binary '','VCWWU7T72A','2026-11-24 17:20:30.223978','Voucher test ec9ed913-ed40-4f09-bce6-acd0a5fd6987','PERCENT',10.00,NULL,NULL,NULL,NULL,NULL,0),(19,_binary '','VC5QKH3Z2U','2026-11-24 17:20:30.335852','Voucher test 2b489c32-de25-40c7-b8f3-94b33e3d63f6','PERCENT',10.00,NULL,NULL,NULL,NULL,NULL,0),(20,_binary '','VCTKGDKDVF','2026-11-24 17:20:30.388042','Voucher test dd967624-fc94-4b6d-861a-85104685848c','FIXED',50000.00,NULL,NULL,NULL,NULL,NULL,1);
/*!40000 ALTER TABLE `vouchers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlists`
--

DROP TABLE IF EXISTS `wishlists`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wishlists` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKl7ao98u2bm8nijc1rv4jobcrx` (`product_id`),
  KEY `FK330pyw2el06fn5g28ypyljt16` (`user_id`),
  CONSTRAINT `FK330pyw2el06fn5g28ypyljt16` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `FKl7ao98u2bm8nijc1rv4jobcrx` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlists`
--

LOCK TABLES `wishlists` WRITE;
/*!40000 ALTER TABLE `wishlists` DISABLE KEYS */;
INSERT INTO `wishlists` VALUES (1,1,1);
/*!40000 ALTER TABLE `wishlists` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-29 22:26:41

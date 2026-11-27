CREATE DATABASE  IF NOT EXISTS `reeminder_salad` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `reeminder_salad`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: reeminder_salad
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `detail_pesanan`
--

DROP TABLE IF EXISTS `detail_pesanan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detail_pesanan` (
  `IDPesanan` varchar(10) NOT NULL,
  `KodeMenu` varchar(10) NOT NULL,
  `Kuantitas` int NOT NULL,
  `HargaSatuan` decimal(12,2) NOT NULL,
  PRIMARY KEY (`IDPesanan`,`KodeMenu`),
  KEY `fk_detail_menu` (`KodeMenu`),
  CONSTRAINT `fk_detail_menu` FOREIGN KEY (`KodeMenu`) REFERENCES `menu` (`KodeMenu`),
  CONSTRAINT `fk_detail_pesanan` FOREIGN KEY (`IDPesanan`) REFERENCES `pesanan` (`IDPesanan`),
  CONSTRAINT `ck_harga` CHECK ((`HargaSatuan` >= 0)),
  CONSTRAINT `ck_kuantitas` CHECK ((`Kuantitas` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detail_pesanan`
--

LOCK TABLES `detail_pesanan` WRITE;
/*!40000 ALTER TABLE `detail_pesanan` DISABLE KEYS */;
INSERT INTO `detail_pesanan` VALUES ('101','SB1',1,24000.00),('101','SW2',1,32500.00),('102','FS2',1,27000.00),('103','SP1',1,30000.00),('103','SW1',2,30000.00),('103','SW2',1,32500.00),('104','SB2',1,33000.00);
/*!40000 ALTER TABLE `detail_pesanan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `menu`
--

DROP TABLE IF EXISTS `menu`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `menu` (
  `KodeMenu` varchar(10) NOT NULL,
  `NamaMenu` varchar(100) NOT NULL,
  PRIMARY KEY (`KodeMenu`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `menu`
--

LOCK TABLES `menu` WRITE;
/*!40000 ALTER TABLE `menu` DISABLE KEYS */;
INSERT INTO `menu` VALUES ('FS2','Fruit Salad 300ml'),('SB1','Salad Box Small'),('SB2','Salad Box Large'),('SP1','Grilled Chicken Salad Wrap'),('SW1','Wheat Chicken Sandwich'),('SW2','Cheese Wheat Chicken Sandwich');
/*!40000 ALTER TABLE `menu` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pelanggan`
--

DROP TABLE IF EXISTS `pelanggan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pelanggan` (
  `IDPelanggan` varchar(10) NOT NULL,
  `NamaPelanggan` varchar(100) NOT NULL,
  `StatusMember` varchar(20) NOT NULL,
  PRIMARY KEY (`IDPelanggan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pelanggan`
--

LOCK TABLES `pelanggan` WRITE;
/*!40000 ALTER TABLE `pelanggan` DISABLE KEYS */;
INSERT INTO `pelanggan` VALUES ('C0439','Sekar','Ada'),('C1177','Wahyu','Ada'),('C1238','Agus','Ada'),('C1517','Dewi','Ada');
/*!40000 ALTER TABLE `pelanggan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pembayaran`
--

DROP TABLE IF EXISTS `pembayaran`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pembayaran` (
  `IDPembayaran` varchar(10) NOT NULL,
  `IDPesanan` varchar(10) NOT NULL,
  `JenisPembayaran` varchar(20) NOT NULL,
  `JenisDiskon` varchar(50) NOT NULL,
  `NominalDiskon` decimal(12,2) NOT NULL DEFAULT '0.00',
  `TotalPembayaran` decimal(12,2) NOT NULL,
  PRIMARY KEY (`IDPembayaran`),
  UNIQUE KEY `IDPesanan` (`IDPesanan`),
  CONSTRAINT `fk_pembayaran_pesanan` FOREIGN KEY (`IDPesanan`) REFERENCES `pesanan` (`IDPesanan`),
  CONSTRAINT `ck_nominal_diskon` CHECK ((`NominalDiskon` >= 0)),
  CONSTRAINT `ck_total_bayar` CHECK ((`TotalPembayaran` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pembayaran`
--

LOCK TABLES `pembayaran` WRITE;
/*!40000 ALTER TABLE `pembayaran` DISABLE KEYS */;
INSERT INTO `pembayaran` VALUES ('PB01','101','Transfer','Tidak Ada',0.00,56500.00),('PB02','102','Tunai','Tidak Ada',0.00,27000.00),('PB03','103','Transfer','Tidak Ada',0.00,122500.00),('PB04','104','Tunai','Tidak Ada',0.00,33000.00);
/*!40000 ALTER TABLE `pembayaran` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pesanan`
--

DROP TABLE IF EXISTS `pesanan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pesanan` (
  `IDPesanan` varchar(10) NOT NULL,
  `Tanggal` date NOT NULL,
  `IDPelanggan` varchar(10) NOT NULL,
  `IDStaff` varchar(10) NOT NULL,
  PRIMARY KEY (`IDPesanan`),
  KEY `fk_pesanan_pelanggan` (`IDPelanggan`),
  KEY `fk_pesanan_staff` (`IDStaff`),
  CONSTRAINT `fk_pesanan_pelanggan` FOREIGN KEY (`IDPelanggan`) REFERENCES `pelanggan` (`IDPelanggan`),
  CONSTRAINT `fk_pesanan_staff` FOREIGN KEY (`IDStaff`) REFERENCES `staff` (`IDStaff`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pesanan`
--

LOCK TABLES `pesanan` WRITE;
/*!40000 ALTER TABLE `pesanan` DISABLE KEYS */;
INSERT INTO `pesanan` VALUES ('101','2026-10-26','C1238','S01'),('102','2026-10-26','C1517','S02'),('103','2026-10-27','C1177','S02'),('104','2026-10-27','C0439','S01');
/*!40000 ALTER TABLE `pesanan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `staff`
--

DROP TABLE IF EXISTS `staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `staff` (
  `IDStaff` varchar(10) NOT NULL,
  `NamaStaff` varchar(100) NOT NULL,
  PRIMARY KEY (`IDStaff`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `staff`
--

LOCK TABLES `staff` WRITE;
/*!40000 ALTER TABLE `staff` DISABLE KEYS */;
INSERT INTO `staff` VALUES ('S01','Angel'),('S02','Cahaya');
/*!40000 ALTER TABLE `staff` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-27 14:03:07

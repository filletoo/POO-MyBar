CREATE DATABASE  IF NOT EXISTS `mybar_bd` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `mybar_bd`;
-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: mybar_bd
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
-- Table structure for table `cliente`
--

DROP TABLE IF EXISTS `cliente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cliente` (
  `cpf` varchar(45) NOT NULL,
  `nome` text NOT NULL,
  `celular` varchar(45) NOT NULL,
  `sexo` varchar(45) NOT NULL,
  PRIMARY KEY (`cpf`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cliente`
--

LOCK TABLES `cliente` WRITE;
/*!40000 ALTER TABLE `cliente` DISABLE KEYS */;
/*!40000 ALTER TABLE `cliente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `configuracao`
--

DROP TABLE IF EXISTS `configuracao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `configuracao` (
  `id` int NOT NULL AUTO_INCREMENT,
  `valor_ingresso_masc` float NOT NULL,
  `valor_ingresso_fem` float NOT NULL,
  `modo_operacao` text NOT NULL,
  `data_liberar` date DEFAULT NULL,
  `hora_liberar` time DEFAULT NULL,
  `data_fechar` date DEFAULT NULL,
  `hora_fechar` time DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `configuracao`
--

LOCK TABLES `configuracao` WRITE;
/*!40000 ALTER TABLE `configuracao` DISABLE KEYS */;
INSERT INTO `configuracao` VALUES (2,30,70,'ATENDIMENTO','2026-12-06','16:12:59','2026-12-06','16:12:50');
/*!40000 ALTER TABLE `configuracao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `conta`
--

DROP TABLE IF EXISTS `conta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `conta` (
  `num` int NOT NULL,
  `status` tinyint NOT NULL DEFAULT '1',
  `data_abertura` date NOT NULL,
  `hora_abertura` time NOT NULL,
  `cliente_cpf` varchar(45) NOT NULL,
  `quem_abriu` int DEFAULT NULL,
  PRIMARY KEY (`num`),
  KEY `cliente_cpf_idx` (`cliente_cpf`),
  KEY `quem_abriu_idx` (`quem_abriu`),
  CONSTRAINT `cliente_cpf` FOREIGN KEY (`cliente_cpf`) REFERENCES `cliente` (`cpf`) ON UPDATE CASCADE,
  CONSTRAINT `quem_abriu` FOREIGN KEY (`quem_abriu`) REFERENCES `usuario` (`cod`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `conta`
--

LOCK TABLES `conta` WRITE;
/*!40000 ALTER TABLE `conta` DISABLE KEYS */;
/*!40000 ALTER TABLE `conta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `forma_pagamento`
--

DROP TABLE IF EXISTS `forma_pagamento`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `forma_pagamento` (
  `id` int NOT NULL AUTO_INCREMENT,
  `forma` varchar(45) NOT NULL,
  `valor` float NOT NULL,
  `ativo` tinyint NOT NULL,
  `conta_num` int NOT NULL,
  `quem_lancou` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `conta_num_idx` (`conta_num`),
  KEY `quemLancou_idx` (`quem_lancou`),
  CONSTRAINT `conta_num` FOREIGN KEY (`conta_num`) REFERENCES `conta` (`num`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `quem_lancou` FOREIGN KEY (`quem_lancou`) REFERENCES `usuario` (`cod`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `forma_pagamento`
--

LOCK TABLES `forma_pagamento` WRITE;
/*!40000 ALTER TABLE `forma_pagamento` DISABLE KEYS */;
/*!40000 ALTER TABLE `forma_pagamento` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `item_da_conta`
--

DROP TABLE IF EXISTS `item_da_conta`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `item_da_conta` (
  `id` int NOT NULL AUTO_INCREMENT,
  `status` varchar(45) DEFAULT NULL,
  `quant` int NOT NULL,
  `data_solicitacao` date DEFAULT NULL,
  `hora_solicitacao` time DEFAULT NULL,
  `data_receb_cozinha` date DEFAULT NULL,
  `hora_receb_cozinha` time DEFAULT NULL,
  `data_entrega_cozinha` date DEFAULT NULL,
  `hora_entrega_cozinha` time DEFAULT NULL,
  `data_receb_bar` date DEFAULT NULL,
  `hora_receb_bar` time DEFAULT NULL,
  `data_entrega_bar` date DEFAULT NULL,
  `hora_entrega_bar` time DEFAULT NULL,
  `conta_num` int NOT NULL,
  `item_de_cardapio_cod` int DEFAULT NULL,
  `descricao` varchar(50) NOT NULL,
  `ativo` tinyint NOT NULL DEFAULT '1',
  `garcom_cod` int DEFAULT NULL,
  `valor` float NOT NULL,
  `quem_lancou_cod` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `conta_num_idx` (`conta_num`),
  KEY `item_de_cardapio_cod_idx` (`item_de_cardapio_cod`),
  KEY `garcom_cod_idx` (`garcom_cod`),
  KEY `quemLancou_idx_` (`quem_lancou_cod`),
  CONSTRAINT `conta_num_` FOREIGN KEY (`conta_num`) REFERENCES `conta` (`num`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `garcom_cod` FOREIGN KEY (`garcom_cod`) REFERENCES `usuario` (`cod`) ON UPDATE CASCADE,
  CONSTRAINT `item_de_cardapio_cod` FOREIGN KEY (`item_de_cardapio_cod`) REFERENCES `item_de_cardapio` (`cod`) ON UPDATE CASCADE,
  CONSTRAINT `quem_lancou_cod` FOREIGN KEY (`quem_lancou_cod`) REFERENCES `usuario` (`cod`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=39 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `item_da_conta`
--

LOCK TABLES `item_da_conta` WRITE;
/*!40000 ALTER TABLE `item_da_conta` DISABLE KEYS */;
/*!40000 ALTER TABLE `item_da_conta` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `item_de_cardapio`
--

DROP TABLE IF EXISTS `item_de_cardapio`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `item_de_cardapio` (
  `cod` int NOT NULL,
  `descricao` text NOT NULL,
  `valor` float NOT NULL,
  `tipo_de_item_cod` int NOT NULL,
  `ativo` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`cod`),
  KEY `tipo_de_item_cod_idx` (`tipo_de_item_cod`),
  CONSTRAINT `tipo_de_item_cod` FOREIGN KEY (`tipo_de_item_cod`) REFERENCES `tipo_de_item` (`cod`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `item_de_cardapio`
--

LOCK TABLES `item_de_cardapio` WRITE;
/*!40000 ALTER TABLE `item_de_cardapio` DISABLE KEYS */;
/*!40000 ALTER TABLE `item_de_cardapio` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tipo_de_item`
--

DROP TABLE IF EXISTS `tipo_de_item`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tipo_de_item` (
  `cod` int NOT NULL,
  `descricao` text NOT NULL,
  `gorjeta` float NOT NULL,
  `cozinha` tinyint NOT NULL,
  `ativo` tinyint NOT NULL DEFAULT '1',
  PRIMARY KEY (`cod`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tipo_de_item`
--

LOCK TABLES `tipo_de_item` WRITE;
/*!40000 ALTER TABLE `tipo_de_item` DISABLE KEYS */;
/*!40000 ALTER TABLE `tipo_de_item` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `cod` int NOT NULL,
  `nome` text NOT NULL,
  `email` text NOT NULL,
  `senha` text NOT NULL,
  `tipo` text NOT NULL,
  PRIMARY KEY (`cod`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-07 15:47:05

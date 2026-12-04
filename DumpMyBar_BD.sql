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
INSERT INTO `cliente` VALUES ('05241920308','Joao Limao','99984399847','Fem'),('11111111111','Carlos','99999999999','MASCULINO'),('11111111113','Daviah','99999999999','MASCULINO'),('11111111114','Teste','99999999999','FEMININO'),('12345678910','Raimundo Moura','86988888888','Masc'),('99999999999','Carlos','99999999999','MASCULINO');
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
INSERT INTO `configuracao` VALUES (2,80,70,'ATENDIMENTO','2026-12-04','16:13:55','2026-12-04','16:13:53');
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
  PRIMARY KEY (`num`),
  KEY `cliente_cpf_idx` (`cliente_cpf`),
  CONSTRAINT `cliente_cpf` FOREIGN KEY (`cliente_cpf`) REFERENCES `cliente` (`cpf`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `conta`
--

LOCK TABLES `conta` WRITE;
/*!40000 ALTER TABLE `conta` DISABLE KEYS */;
INSERT INTO `conta` VALUES (1,0,'2026-11-29','18:54:00','05241920308'),(2,1,'2026-12-04','14:37:00','11111111113'),(120,0,'2026-11-29','19:26:00','12345678910'),(666,1,'2026-12-04','14:32:00','99999999999'),(888,1,'2026-12-04','15:16:00','11111111114');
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
  PRIMARY KEY (`id`),
  KEY `conta_num_idx` (`conta_num`),
  CONSTRAINT `conta_num` FOREIGN KEY (`conta_num`) REFERENCES `conta` (`num`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `forma_pagamento`
--

LOCK TABLES `forma_pagamento` WRITE;
/*!40000 ALTER TABLE `forma_pagamento` DISABLE KEYS */;
INSERT INTO `forma_pagamento` VALUES (1,'CREDITO',20,1,120),(2,'ESPECIE',80,1,120),(3,'PIX',914.72,1,120),(4,'CREDITO',70,1,888),(6,'CREDITO',150.15,1,1);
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
  `valor_especial` float DEFAULT NULL,
  `ativo` tinyint NOT NULL DEFAULT '1',
  `garcom_cod` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `conta_num_idx` (`conta_num`),
  KEY `item_de_cardapio_cod_idx` (`item_de_cardapio_cod`),
  KEY `garcom_cod_idx` (`garcom_cod`),
  CONSTRAINT `conta_num_` FOREIGN KEY (`conta_num`) REFERENCES `conta` (`num`),
  CONSTRAINT `garcom_cod` FOREIGN KEY (`garcom_cod`) REFERENCES `usuario` (`cod`) ON UPDATE CASCADE,
  CONSTRAINT `item_de_cardapio_cod` FOREIGN KEY (`item_de_cardapio_cod`) REFERENCES `item_de_cardapio` (`cod`) ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `item_da_conta`
--

LOCK TABLES `item_da_conta` WRITE;
/*!40000 ALTER TABLE `item_da_conta` DISABLE KEYS */;
INSERT INTO `item_da_conta` VALUES (11,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,120,NULL,'gorjeta',28.72,1,NULL),(12,'ENTREGUE',6,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,120,6789,'Bebida',0,1,NULL),(13,'ENTREGUE',20,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,120,10,'Cerveja',0,1,NULL),(14,'ENTREGUE',4,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,120,6565,'Filé',0,1,NULL),(15,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'gorjeta',0.15,1,NULL),(16,'ENTREGUE',2,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,6789,'Bebida',0,1,NULL),(17,'ENTREGUE',1,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,6789,'Bebida',0,1,NULL),(18,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,888,NULL,'Entrada',70,1,NULL),(19,NULL,1,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,2,NULL,'gorjeta',0.1,1,NULL),(20,'ENTREGUE',2,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,2,6789,'Bebida',NULL,1,NULL);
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
INSERT INTO `item_de_cardapio` VALUES (10,'Cerveja',20.5,20,1),(6565,'Filé',69,6565,1),(6789,'Bebida',50,12,1),(8900,'Rayron daviah',56,1234,1);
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
INSERT INTO `tipo_de_item` VALUES (12,'Sexo',0.1,0,1),(20,'Cerveja',0.2,1,1),(1234,'Bebida',10,0,1),(6565,'Filé',10,1,1);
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
INSERT INTO `usuario` VALUES (1010,'Raryon','rayron@davi','1234','GARCOM'),(1234,'Carlos','carlos@gmail.com','1234','ADMINISTRADOR'),(2020,'Celso','carlos@gmail.com','1234','ATENDENTE_BALCAO'),(5678,'Eduardo','eduardo@gmail.com','4567','GARCOM');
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

-- Dump completed on 2026-12-04 19:04:00

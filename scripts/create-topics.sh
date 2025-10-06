#!/bin/bash
echo "Waiting for Kafka to be ready..."
sleep 10

echo "Creating Kafka topics..."
kafka-topics --bootstrap-server kafka:29092 --create --if-not-exists --topic request-logs --partitions 3 --replication-factor 1
kafka-topics --bootstrap-server kafka:29092 --create --if-not-exists --topic error-logs --partitions 3 --replication-factor 1
kafka-topics --bootstrap-server kafka:29092 --create --if-not-exists --topic performance-logs --partitions 3 --replication-factor 1

echo "Topics created!"
kafka-topics --bootstrap-server kafka:29092 --list
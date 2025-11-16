#!/bin/bash
set -e  # Detiene el script si algo falla

echo "🚀 Creando red compartida (si no existe)..."
docker network create microservices-net >/dev/null 2>&1 || true

echo "🚀 Levantando servicios..."

if [ -d "../Keycloak" ]; then
  echo "Levantando Keycloak..."
  docker compose -f ../Keycloak/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Keycloak"
fi

if [ -d "../Ms-Auth" ]; then
  echo "Levantando Auth..."
  docker compose -f ../Ms-Auth/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Ms-Auth"
fi

# --- Ms-Solicitudes ---
if [ -d "../Ms-Solicitudes" ]; then
  echo "Levantando Ms-Solicitudes..."
  docker compose -f ../Ms-Solicitudes/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Ms-Solicitudes"
fi

# --- Ms-Depositos ---
if [ -d "../Ms-Depositos" ]; then
  echo "Levantando Ms-Depositos..."
  docker compose -f ../Ms-Depositos/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Ms-Depositos"
fi

# --- Ms-Flota ---
if [ -d "../Ms-Flota" ]; then
  echo "Levantando Ms-Flota..."
  docker compose -f ../Ms-Flota/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Ms-Flota"
fi

# --- Ms-Rutas ---
if [ -d "../Ms-Rutas" ]; then
  echo "Levantando Ms-Rutas..."
  docker compose -f ../Ms-Rutas/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Ms-Rutas"
fi

# --- Ms-Flota ---
if [ -d "../Ms-Tarifas" ]; then
  echo "Levantando Ms-Tarifas..."
  docker compose -f ../Ms-Tarifas/docker-compose.yml up -d
else
  echo "⚠️  No se encontró carpeta Ms-Tarifas"
fi

# --- Gateway ---
if [ -d "../Gateway" ]; then
  echo "Levantando Gateway ..."
  docker compose -f ../Gateway/docker-compose.yml up -d
else
  echo "No se encontro la carpeta de Gateway"
fi


echo "✅ Todos los servicios levantados correctamente."
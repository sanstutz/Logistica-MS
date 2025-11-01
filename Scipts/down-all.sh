#!/bin/bash
set -e  # Detiene el script si algo falla

echo "🚀 Deteniendo servicios..."

# --- Ms-Solicitudes ---
if [ -d "../Ms-Solicitudes" ]; then
  echo "Deteniendo Ms-Solicitudes..."
  docker compose -f ../Ms-Solicitudes/docker-compose.yml down
else
  echo "⚠️  No se encontró carpeta Ms-Solicitudes"
fi

# --- Ms-Depositos ---
if [ -d "../Ms-Depositos" ]; then
  echo "Deteniendo Ms-Depositos..."
  docker compose -f ../Ms-Depositos/docker-compose.yml down
else
  echo "⚠️  No se encontró carpeta Ms-Depositos"
fi

# --- Ms-Flota ---
if [ -d "../Ms-Flota" ]; then
  echo "Deteniendo Ms-Flota..."
  docker compose -f ../Ms-Flota/docker-compose.yml down
else
  echo "⚠️  No se encontró carpeta Ms-Flota"
fi

# --- Ms-Rutas ---
if [ -d "../Ms-Rutas" ]; then
  echo "Deteniendo Ms-Rutas..."
  docker compose -f ../Ms-Rutas/docker-compose.yml down
else
  echo "⚠️  No se encontró carpeta Ms-Rutas"
fi

# --- Ms-Flota ---
if [ -d "../Ms-Tarifas" ]; then
  echo "Deteniendo Ms-Tarifas..."
  docker compose -f ../Ms-Tarifas/docker-compose.yml down
else
  echo "⚠️  No se encontró carpeta Ms-Tarifas"
fi

echo "✅ Todos los servicios levantados correctamente."
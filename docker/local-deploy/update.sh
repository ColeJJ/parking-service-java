# pulls the new image of the parking-service without deleting postgre db data
docker compose stop app
docker compose pull app
docker compose up -d app
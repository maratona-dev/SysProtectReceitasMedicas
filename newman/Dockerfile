FROM postman/newman:6

WORKDIR /etc/newman

COPY SysProtect.postman_collection.json ./SysProtect.postman_collection.json

ENTRYPOINT ["newman", "run", "SysProtect.postman_collection.json"]

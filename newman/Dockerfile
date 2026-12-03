FROM postman/newman:6

WORKDIR /etc/newman

COPY SysProtect.postman_collection.json ./SysProtect.postman_collection.json
COPY config.sh ./config.sh.sh
COPY install_and_test_newman.sh ./install_and_test_newman.sh

ENTRYPOINT ["newman", "run", "SysProtect.postman_collection.json"]
# install docker

```
sudo apt update && sudo apt upgrade -y
sudo apt install -y ca-certificates curl
sudo install -m 0755 -d /etc/apt/keyrings
sudo curl -fsSL https://download.docker.com/linux/debian/gpg -o /etc/apt/keyrings/docker.asc
sudo chmod a+r /etc/apt/keyrings/docker.asc

echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.asc] https://download.docker.com/linux/debian \
  $(. /etc/os-release && echo "$VERSION_CODENAME") stable" | \
  sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

sudo apt update

sudo apt install -y \
  docker-ce \
  docker-ce-cli \
  containerd.io \
  docker-buildx-plugin \
  docker-compose-plugin

sudo systemctl enable --now docker

docker --version
docker compose version

sudo systemctl enable docker
sudo systemctl enable containerd

sudo systemctl status docker --no-pager

sudo groupadd -f docker
sudo usermod -aG docker "$USER"
newgrp docker

sudo systemctl status docker --no-pager

docker info
```

# install project
```
git clone https://github.com/maratona-dev/SysProtectReceitasMedicas.git
cd SysProtectReceitasMedicas
cp .env.example .env
docker compose up -d
docker compose ps`
```
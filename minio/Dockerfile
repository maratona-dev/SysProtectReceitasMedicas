FROM python:3.13-slim-bookworm

WORKDIR /app
COPY server.py .

ENV TZ=America/Sao_Paulo

EXPOSE 9000

CMD ["python", "server.py"]

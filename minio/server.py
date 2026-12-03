#!/usr/bin/env python3
"""MinIO fake/leve para desenvolvimento local.

Simula o suficiente da API S3/MinIO para o backend subir e funcionar
em ambiente de desenvolvimento:
  - GET  /minio/health/live  -> 200
  - GET  /minio/health/ready -> 200
  - PUT/POST /<bucket>/<object>  -> armazena o corpo em /data/<bucket>/<object>
  - GET /<bucket>/<object>       -> devolve o arquivo armazenado
  - DELETE /<bucket>/<object>    -> remove o arquivo
  - HEAD /<bucket>/<object>      -> 200 se existe, 404 se nao
  - PUT /<bucket>                -> cria bucket (diretorio)
  - GET /<bucket>                -> lista objetos (XML simples)
  - Qualquer outra requisicao    -> 200 OK
"""

import os
import sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import unquote

DATA_ROOT = "/data"
PORT = int(os.environ.get("MINIO_PORT", "9000"))


def _safe_path(bucket, object_name):
    """Retorna o caminho absoluto do objeto dentro de DATA_ROOT."""
    bucket = unquote(bucket).strip("/")
    object_name = unquote(object_name).strip("/")
    # Previne path traversal
    safe_bucket = os.path.basename(bucket)
    safe_obj = os.path.basename(object_name)
    return os.path.join(DATA_ROOT, safe_bucket, safe_obj)


class Handler(BaseHTTPRequestHandler):
    server_version = "FakeMinIO/1.0"

    def _send(self, code, body=b"", content_type="application/octet-stream"):
        self.send_response(code)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Content-Type", content_type)
        self.send_header("Access-Control-Allow-Origin", "*")
        self.end_headers()
        if self.command != "HEAD":
            self.wfile.write(body)

    def _path_parts(self):
        # Remove a barra inicial e divide em [bucket, objeto...]
        parts = [p for p in self.path.split("?")[0].split("/") if p]
        return parts

    def do_HEAD(self):
        self._handle("HEAD")

    def do_GET(self):
        self._handle("GET")

    def do_PUT(self):
        self._handle("PUT")

    def do_POST(self):
        self._handle("POST")

    def do_DELETE(self):
        self._handle("DELETE")

    def _handle(self, method):
        parts = self._path_parts()

        # Healthchecks do MinIO
        if parts == ["minio", "health", "live"] or parts == ["minio", "health", "ready"]:
            self._send(200, b"ok", "text/plain")
            return

        if len(parts) == 0:
            self._send(200, b"FakeMinIO running", "text/plain")
            return

        bucket = parts[0]

        # Operacoes em nível de bucket: PUT /<bucket> cria, GET /<bucket> lista
        if len(parts) == 1:
            if method == "PUT":
                os.makedirs(os.path.join(DATA_ROOT, bucket), exist_ok=True)
                self._send(200, b"")
                return
            if method == "GET":
                bucket_dir = os.path.join(DATA_ROOT, bucket)
                objects = []
                if os.path.isdir(bucket_dir):
                    for root, _dirs, files in os.walk(bucket_dir):
                        for f in files:
                            full = os.path.join(root, f)
                            rel = os.path.relpath(full, bucket_dir)
                            objects.append(rel)
                xml = "".join(f"<Key>{o}</Key>" for o in objects)
                body = f'<?xml version="1.0"?><ListBucketResult><Contents>{xml}</Contents></ListBucketResult>'.encode()
                self._send(200, body, "application/xml")
                return
            if method == "DELETE":
                import shutil
                bucket_dir = os.path.join(DATA_ROOT, bucket)
                if os.path.isdir(bucket_dir):
                    shutil.rmtree(bucket_dir)
                self._send(204, b"")
                return

        # Operacoes em nível de objeto: /<bucket>/<object>
        if len(parts) >= 2:
            object_name = "/".join(parts[1:])
            path = _safe_path(bucket, object_name)

            if method in ("PUT", "POST"):
                os.makedirs(os.path.dirname(path), exist_ok=True)
                length = int(self.headers.get("Content-Length", 0))
                body = self.rfile.read(length)
                with open(path, "wb") as f:
                    f.write(body)
                self._send(200, b"")
                return

            if method == "GET":
                if os.path.isfile(path):
                    with open(path, "rb") as f:
                        self._send(200, f.read(), "application/octet-stream")
                else:
                    self._send(404, b"NotFound", "application/xml")
                return

            if method == "HEAD":
                if os.path.isfile(path):
                    self._send(200, b"")
                else:
                    self._send(404, b"", "application/xml")
                return

            if method == "DELETE":
                if os.path.isfile(path):
                    os.remove(path)
                self._send(204, b"")
                return

        self._send(404, b"NotFound", "application/xml")

    def log_message(self, fmt, *args):  # silencia logs de acesso
        return


def main():
    os.makedirs(DATA_ROOT, exist_ok=True)
    server = ThreadingHTTPServer(("0.0.0.0", PORT), Handler)
    print(f"FakeMinIO listening on 0.0.0.0:{PORT} (data={DATA_ROOT})", flush=True)
    server.serve_forever()


if __name__ == "__main__":
    main()

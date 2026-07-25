# Library API

## Requirements

- podman - <https://podman.io/>
- mise - <https://mise.jdx.dev/>

### How to run

```text
mise trust
mise install
mise run minikube
```

It should build everything and deploy it to Minikube via ArgoCD and also the task exposes the ArgoCD UI to localhost.

Minikube can face some issues with : <https://github.com/kubernetes/minikube/issues/18831>

```text
/proc/sys/fs/inotify/max_user_instances
/proc/sys/fs/inotify/max_user_watches
```

It can be bumped on local system, and then It's mirrored to Minikube

Minikube config (might need more but for a minimal deployment it "works", the gc cycle might require more)

```json
{
    "cpus": "4",
    "driver": "podman",
    "memory": "8192",
    "rootless": true
}
```

## Overview

API for accessing library resources.

Loan, review, return, search, browse, etc.

gRPC, GraphQL, Model Context Protocol (MCP), and Representational State Transfer (REST).

Dataset - <https://huggingface.co/datasets/mangila/openlibrary-dumps>

### API

Quarkus API in `/api` folder

### Documentation

VitePress site in `/docs` folder

### ETL

Extract Transform and Load (ETL) in `/etl` folder

### Kubernetes

Kubernetes Kustomize deployment in `/k8s` folder

### Tests

Performance (k6) and Smoke (.http) tests in `/tests` folder

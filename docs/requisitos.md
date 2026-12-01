# Especificação de Requisitos — Loja de Vestuário

**UBI · Programação Orientada a Objetos · 2026/2027**
**Grupo:** João Vitor Silva · Rui Machado · Marcus
**Versão:** rascunho 0.1

---

## 1. Introdução

### 1.1 Objetivo
Este documento descreve os requisitos da aplicação de ponto de venda (POS) e gestão de retalho de uma loja de vestuário (nome fictício). A aplicação gere o catálogo de roupa, o stock em vários locais, os clientes, as vendas/encomendas, as entregas e os relatórios.

### 1.2 Âmbito
- Aplicação de consola (CLI) em Java.
- Utilizada pelos funcionários da loja (um único tipo de utilizador nesta versão).
- Os dados ficam guardados em ficheiros através de serialização Java.

### 1.3 Definições
| Termo | Significado |
|---|---|
| POS | Ponto de venda: registo de vendas ao balcão |
| Local | Armazém, loja física ou loja online, onde existe stock |
| Rutura de stock | Quando a quantidade de um produto num local fica abaixo do mínimo |
| Campanha | Desconto com período de validade, geral, por categoria ou por fidelização |
| Talão / Fatura | Documento emitido após uma venda; a fatura tem o NIF do cliente |

---

## 2. Requisitos Funcionais

### 2.1 Produtos (catálogo)
| ID | Requisito | Prioridade |
|---|---|---|
| RF01 | Registar produtos com código, nome, cor, tamanho, preço, categoria (mulher, homem, criança, unissexo) e coleção | Alta |
| RF02 | Suportar vários tipos de peça (camisola, calça, vestido, casaco), cada um com os seus tamanhos | Alta |
| RF03 | Calcular o preço final com IVA (23%) e taxas próprias de cada tipo | Alta |
| RF04 | Listar e pesquisar produtos por código, categoria, coleção e estação do ano | Média |
| RF05 | Alterar o preço de um produto | Média |

### 2.2 Stock
| ID | Requisito | Prioridade |
|---|---|---|
| RF06 | Registar locais: armazéns, lojas físicas e loja online | Alta |
| RF07 | Registar entradas e saídas de stock por produto e local | Alta |
| RF08 | Transferir stock entre locais | Alta |
| RF09 | Emitir alertas de rutura quando o stock fica abaixo do mínimo | Alta |
| RF10 | Sugerir encomendas ao fornecedor do produto em rutura | Média |

### 2.3 Clientes (CRM)
| ID | Requisito | Prioridade |
|---|---|---|
| RF11 | Registar clientes com nome, NIF, email, telefone e moradas | Alta |
| RF12 | Consultar o histórico de compras de um cliente | Alta |
| RF13 | Registar preferências de estilo (categorias, cores, tamanho) | Média |
| RF14 | Programa de fidelização: pontos por compra e níveis Bronze/Prata/Ouro | Média |

### 2.4 Campanhas
| ID | Requisito | Prioridade |
|---|---|---|
| RF15 | Criar campanhas de desconto com datas de início e fim | Alta |
| RF16 | Campanhas gerais, por categoria e para clientes fidelizados | Média |
| RF17 | Aplicar automaticamente o melhor desconto ativo numa venda | Média |

### 2.5 Vendas, encomendas e entregas
| ID | Requisito | Prioridade |
|---|---|---|
| RF18 | Registar vendas/encomendas com várias linhas (produto e quantidade) | Alta |
| RF19 | Abater o stock do local onde a venda é feita | Alta |
| RF20 | Acompanhar o estado da encomenda (criada, paga, em preparação, enviada, entregue, cancelada) | Alta |
| RF21 | Planear entregas ao domicílio com morada, transportadora e data prevista | Média |
| RF22 | Emitir fatura (com NIF) ou talão | Alta |

### 2.6 Relatórios
| ID | Requisito | Prioridade |
|---|---|---|
| RF23 | Produtos mais e menos vendidos | Alta |
| RF24 | Clientes com maior volume de compras | Alta |
| RF25 | Faturação total por dia, semana e mês | Alta |

### 2.7 Dados
| ID | Requisito | Prioridade |
|---|---|---|
| RF26 | Guardar todos os dados em ficheiro ao sair | Alta |
| RF27 | Carregar os dados guardados ao iniciar | Alta |

---

## 3. Requisitos Não-Funcionais

| ID | Requisito |
|---|---|
| RNF01 | Desenvolvida em Java 17 ou superior, com Maven |
| RNF02 | Interface em modo texto (CLI) |
| RNF03 | Persistência apenas com serialização Java (`File` e `ObjectStreams`), sem bases de dados |
| RNF04 | Uso de herança, classes abstratas, interfaces, overloading e overriding |
| RNF05 | Todo o código documentado com JavaDoc |
| RNF06 | Testes unitários com JUnit 5 |
| RNF07 | Distribuída como ficheiro `.jar` executável |
| RNF08 | Entradas inválidas do utilizador não terminam a aplicação |
| RNF09 | Valores monetários apresentados com 2 casas decimais e símbolo € |

---

## 4. Por definir com a docente
- Se é preciso distinguir perfis de utilizador (gerente / funcionário).
- Se as vendas online e na loja física têm regras diferentes.

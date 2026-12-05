# Especificação de Requisitos — Loja de Vestuário

**UBI · Programação Orientada a Objetos · 2026/2027**
**Grupo:** João Vitor Silva · Rui Machado · Marcus Fernandes · Mário Eduardo
**Versão:** 1.1 — 5 de dezembro de 2026

---

## 1. Introdução

### 1.1 Objetivo
Este documento especifica os requisitos funcionais e não-funcionais da aplicação de ponto de venda (POS) e gestão de retalho de uma loja de vestuário (nome fictício), desenvolvida para o trabalho prático de Programação Orientada a Objetos (tema 4 do enunciado). A aplicação gere o catálogo de roupa, o stock em vários locais, os clientes, as vendas e encomendas, as entregas e os relatórios estatísticos.

### 1.2 Âmbito
- Aplicação de consola (CLI) em Java, usada pelos funcionários da loja (um único tipo de utilizador nesta versão).
- Os dados ficam guardados em ficheiro através de serialização Java, sem base de dados.
- Fora do âmbito: interface gráfica, pagamentos eletrónicos reais, integração com transportadoras e perfis de utilizador.

### 1.3 Definições
| Termo | Significado |
|---|---|
| POS | Ponto de venda: registo de vendas ao balcão |
| Local | Armazém, loja física ou loja online, onde existe stock |
| Rutura de stock | Quantidade de um produto num local abaixo do mínimo definido |
| Campanha | Desconto com período de validade, geral, por categoria ou por fidelização |
| Talão / Fatura | Documento emitido após uma venda paga; a fatura tem os dados fiscais (NIF) do cliente |
| Consumidor final | Venda ao balcão a um cliente não identificado |
| RF / RNF / RN | Requisito funcional / não-funcional / regra de negócio |

### 1.4 Referências
Enunciado do Trabalho Prático 2026/2027 (UBI), tema 4: Loja de Vestuário (Moda e Retalho).

---

## 2. Descrição geral

A aplicação organiza-se em cinco módulos ligados por um menu principal: **Clientes**, **Produtos**, **Stock**, **Encomendas** (com o histórico de compras e as entregas) e **Relatórios**. Todos partilham o mesmo conjunto de dados, carregado ao iniciar e guardado ao sair, em `dados/loja.dat`. Quando o modelo de dados muda, o ficheiro antigo deixa de ser compatível e deve ser apagado.

---

## 3. Requisitos Funcionais

Estado: **Implementado** (disponível no menu) ou **Classes e testes** (o modelo e os testes unitários existem, mas ainda não há opção no menu).

### 3.1 Produtos (catálogo)
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF01 | Registar produtos com código, nome, cor, tamanho, preço, categoria (mulher, homem, criança, unissexo) e coleção | Alta | Implementado |
| RF02 | Suportar vários tipos de peça (camisola, calça, vestido, casaco), cada um com os seus tamanhos | Alta | Implementado |
| RF03 | Calcular o preço final com IVA (23%) e taxas próprias de cada tipo | Alta | Implementado |
| RF04 | Listar e pesquisar produtos por código, categoria, coleção e estação do ano | Média | Implementado |
| RF05 | Alterar o preço de um produto | Média | Implementado |

### 3.2 Stock
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF06 | Registar locais: armazéns, lojas físicas e loja online | Alta | Implementado |
| RF07 | Registar entradas e saídas de stock por produto e local | Alta | Implementado |
| RF08 | Transferir stock entre locais | Alta | Implementado |
| RF09 | Emitir alertas de rutura quando o stock fica abaixo do mínimo | Alta | Implementado |
| RF10 | Sugerir encomendas ao fornecedor do produto em rutura | Média | Classes e testes |

### 3.3 Clientes (CRM)
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF11 | Registar clientes com nome, NIF, email, telefone e moradas | Alta | Implementado |
| RF12 | Consultar o histórico de compras de um cliente (Encomendas, opção 7) | Alta | Implementado |
| RF13 | Registar preferências de estilo (categorias, cores, tamanho) | Média | Classes e testes |
| RF14 | Programa de fidelização: pontos por compra e níveis Bronze/Prata/Ouro | Média | Implementado |

### 3.4 Campanhas
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF15 | Criar campanhas de desconto com datas de início e fim | Alta | Classes e testes |
| RF16 | Campanhas gerais, por categoria e para clientes fidelizados | Média | Classes e testes |
| RF17 | Aplicar automaticamente o melhor desconto ativo numa venda | Média | Classes e testes |

### 3.5 Vendas, encomendas e entregas
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF18 | Registar vendas/encomendas com várias linhas (produto e quantidade) | Alta | Implementado |
| RF19 | Abater o stock do local onde a venda é feita | Alta | Implementado |
| RF20 | Acompanhar o estado da encomenda (criada, paga, em preparação, enviada, entregue, cancelada) | Alta | Implementado |
| RF21 | Planear entregas ao domicílio com morada, transportadora e data prevista (Encomendas, opção 8) | Média | Implementado |
| RF22 | Emitir fatura (com NIF) ou talão | Alta | Implementado |

### 3.6 Relatórios
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF23 | Produtos mais e menos vendidos | Alta | Implementado |
| RF24 | Clientes com maior volume de compras | Alta | Implementado |
| RF25 | Faturação total por dia, semana e mês | Alta | Implementado |

### 3.7 Dados
| ID | Requisito | Prioridade | Estado |
|---|---|---|---|
| RF26 | Guardar todos os dados em ficheiro ao sair | Alta | Implementado |
| RF27 | Carregar os dados guardados ao iniciar | Alta | Implementado |

**Resumo:** 27 requisitos funcionais; 22 implementados com menu e 5 com classes e testes mas sem menu (RF10, RF13, RF15, RF16, RF17).

---

## 4. Requisitos Não-Funcionais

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
| RNF10 | A gravação não pode destruir os dados anteriores se falhar (ficheiro temporário) |
| RNF11 | Um ficheiro de dados ilegível não impede o arranque |

---

## 5. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | O preço unitário de uma linha é copiado do produto no momento da venda; alterar o preço depois não muda vendas antigas |
| RN02 | Só se adicionam ou removem produtos de uma encomenda no estado CRIADA |
| RN03 | Estados da encomenda: CRIADA, PAGA, EM_PREPARACAO, ENVIADA, ENTREGUE e CANCELADA; não são permitidos saltos |
| RN04 | Não se paga uma encomenda vazia; ao pagar, o stock tem de chegar para todas as linhas, senão nada é alterado |
| RN05 | A venda sai de um local que venda ao público (loja física ou online); um armazém não vende |
| RN06 | Na aplicação, só se cancelam encomendas ainda não pagas |
| RN07 | Encomenda com cliente emite fatura (exige NIF); sem cliente emite talão; só se emitem documentos de encomendas pagas |
| RN08 | Stock mínimo por omissão: 20 num armazém, 10 na loja online e 5 numa loja física |
| RN09 | Um armazém tem capacidade máxima de peças; entradas além da capacidade são recusadas |
| RN10 | Os relatórios só contam encomendas pagas; consumidores finais não entram no ranking de clientes |
| RN11 | Ao pagar uma encomenda com cliente, ele ganha 1 ponto por cada euro completo do total; consumidores finais não ganham pontos |
| RN12 | Só se planeiam entregas de encomendas pagas, com cliente, numa das moradas dele; no máximo uma entrega por encomenda |
| RN13 | Expedir uma entrega passa a encomenda a ENVIADA e confirmá-la passa-a a ENTREGUE; só se confirma uma entrega expedida e uma entrega terminada não se reagenda |

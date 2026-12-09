# Roteiro do vídeo da Entrega 2

Duração planejada de 14 minutos. Grave primeiro a demonstração e depois a apresentação do código. Use uma base de demonstração para que o reset possa apagar os registros criados durante a gravação.

| Tempo | Demonstração |
|---|---|
| 0:00–0:45 | Apresente a equipe e o objetivo. Mostre o comando do Maven Wrapper e abra a página inicial. |
| 0:45–2:15 | Mostre o diário com o seed, a ordem inicial por ano decrescente, a ordenação por título, autores, status e nota, e os campos ausentes como `-`. Demonstre busca e gráficos. |
| 2:15–3:45 | Cadastre e edite um autor, escolha a nacionalidade e mostre a validação de nome duplicado e de datas. |
| 3:45–5:45 | Cadastre um livro com o autor existente. Mostre os campos para criar outro autor e um tema no mesmo formulário. Selecione `Want to read`, informe prioridade, recomendação e observações, e salve livro e leitura juntos. Tente excluir o autor vinculado e mostre o título na mensagem. |
| 5:45–7:45 | Passe a leitura para `Reading`, mostre prioridade limpa e detalhes preservados. Tente salvar `Read` sem ano e com nota fora do passo de 0,5. Corrija, salve e volte para `Paused` mostrando cancelamento e aceitação da confirmação que limpa ano e nota. Adicione uma releitura em separado. |
| 7:45–9:15 | Pare o processo, execute novamente o comando e recarregue a página. Busque o livro criado e mostre que as duas leituras e o tema continuam disponíveis. |
| 9:15–10:45 | Exclua uma leitura individual. Exclua o livro após mostrar a contagem de leituras restantes e confira o diário. Exclua o autor agora desvinculado. Confirme o reset e mostre as contagens do seed novamente. |
| 10:45–12:00 | Mostre o controller, uma chamada HTTP real, o formato de erro e os repositórios JPA. |
| 12:00–13:15 | Mostre no serviço como a mesma transação salva o livro, os novos autores e temas e a primeira leitura. Mostre a cascata, o remapeamento dos IDs no reset e a configuração de H2 em arquivo. |
| 13:15–14:00 | Mostre o `store.js` com `fetch` e URLs relativas e indique onde o formulário exibe as mensagens do servidor. Mostre o resultado dos testes de integração. |

Antes de enviar, confira o acesso ao vídeo em uma janela anônima. Inclua o link no README e no e-mail de submissão, junto com a autoavaliação da equipe. Publique a tag `delivery-2` no commit escolhido para avaliação.

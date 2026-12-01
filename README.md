# Forma3D Studio Android
Cliente Android para geração real de modelos 3D com TripoSR (MIT). Não há cobrança pelo app nem chave de API. O motor precisa de um computador ou sessão GPU externa; não está embutido no APK.

## Executar o motor
Em Google Colab com GPU, execute:
```python
!git clone https://github.com/Mitsuk3/Forma3D.git
%cd Forma3D/server
!python setup.py
!python app.py
```
Abra o app Android e informe o endereço HTTPS temporário gradio.live exibido no console. A sessão precisa permanecer ativa. O link é público, compartilhe apenas com pessoas de confiança; não envie imagens privadas. O Colab possui cotas e pode interromper sessões. O uso em computador próprio evita depender da cota gratuita.

## Android
O aplicativo oferece conexão ao servidor, upload de imagem pelo seletor Android, visualização 3D interativa e download dos arquivos GLB e OBJ. A geometria é gerada pelo servidor TripoSR, não por um exemplo fictício. Sem geração local, rig ou animações nesta versão.
Build: GitHub Actions > Android APK. Releases contém o APK de depuração quando a compilação tiver sucesso.

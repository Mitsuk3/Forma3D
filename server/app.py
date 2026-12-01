import gradio as gr
import torch, trimesh, subprocess, sys, uuid, shutil
from pathlib import Path
from PIL import Image, ImageOps
ROOT=Path(__file__).resolve().parent
REPO=ROOT/'TripoSR'
def generate(image,quality,remove):
    if not image: raise gr.Error('Selecione uma imagem.')
    job=ROOT/'outputs'/uuid.uuid4().hex
    job.mkdir(parents=True)
    source=job/'reference.png'
    with Image.open(image) as im:
        im=ImageOps.exif_transpose(im).convert('RGBA')
        im.thumbnail((1536,1536))
        if not remove: im=Image.alpha_composite(Image.new('RGBA',im.size,(128,128,128,255)),im).convert('RGB')
        im.save(source)
    cmd=[sys.executable,str(REPO/'run.py'),str(source),'--device','cuda:0' if torch.cuda.is_available() else 'cpu','--mc-resolution',str(int(quality)),'--chunk-size','4096','--model-save-format','glb','--output-dir',str(job/'result')]
    if not remove: cmd.append('--no-remove-bg')
    with (job/'log.txt').open('w') as log:
        proc=subprocess.run(cmd,cwd=REPO,stdout=log,stderr=subprocess.STDOUT)
    if proc.returncode: raise gr.Error('Falha no motor. Consulte o log da sessão do servidor.')
    raw=job/'result'/'0'/'mesh.glb'
    if not raw.is_file(): raise gr.Error('O motor não gerou a malha.')
    scene=trimesh.load(raw,force='scene')
    if not scene.geometry or not sum(len(m.faces) for m in scene.geometry.values()): raise gr.Error('Malha vazia.')
    glb=job/'forma3d.glb'; obj=job/'forma3d.obj'
    shutil.copyfile(raw,glb); scene.to_geometry().export(obj,file_type='obj')
    return str(glb),str(glb),str(obj),'Modelo gerado: '+str(sum(len(m.faces) for m in scene.geometry.values()))+' faces.'
with gr.Blocks(theme=gr.themes.Soft(primary_hue='violet',neutral_hue='slate'),title='Forma3D Studio') as app:
    gr.Markdown('# Forma3D Studio\nImagem para 3D • TripoSR')
    gr.Markdown('Processador: '+('GPU' if torch.cuda.is_available() else 'CPU (lento)'))
    image=gr.Image(type='filepath',label='Imagem de referência')
    quality=gr.Radio(['128','192','256'],value='128',label='Resolução da malha')
    remove=gr.Checkbox(value=True,label='Remover fundo')
    start=gr.Button('Gerar modelo 3D',variant='primary')
    preview=gr.Model3D(label='Visualizador 3D')
    status=gr.Textbox(label='Resultado',interactive=False)
    glb=gr.File(label='Baixar GLB'); obj=gr.File(label='Baixar OBJ')
    start.click(generate,[image,quality,remove],[preview,glb,obj,status],concurrency_limit=1)
if __name__=='__main__': app.queue(max_size=4).launch(share=True,server_name='127.0.0.1')

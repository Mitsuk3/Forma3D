from pathlib import Path
import subprocess, sys
ROOT=Path(__file__).resolve().parent
def run(*a): subprocess.run(a,cwd=ROOT,check=True)
def pip(*a): run(sys.executable,'-m','pip','install',*a)
if not (ROOT/'TripoSR'/'run.py').exists():
    run('git','clone','--depth','1','https://github.com/VAST-AI-Research/TripoSR.git','TripoSR')
try: import torch
except ImportError: pip('torch')
pip('numpy<2','omegaconf==2.3.0','Pillow>=10','einops>=0.7','transformers==4.35.2','huggingface-hub>=0.23,<1','trimesh>=4.6,<5','rembg[cpu]>=2.0.60,<2.0.70','imageio[ffmpeg]','xatlas','moderngl','gradio>=5,<6','cmake>=3.24','ninja','scikit-build-core','pybind11','setuptools','wheel')
pip('--no-build-isolation','git+https://github.com/tatsy/torchmcubes.git')

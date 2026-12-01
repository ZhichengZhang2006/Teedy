import os,json,subprocess,urllib.request,time,sys
from pathlib import Path
K='D:/Software_Engineering_Apps/tools/kubectl.exe'
env=os.environ.copy();env['KUBECONFIG']='D:/Software_Engineering_Apps/data/kubeconfig'
def k(args,data=None):
 r=subprocess.run([K,*args],input=data,capture_output=True,env=env,timeout=360);assert r.returncode==0,r.stderr.decode(errors='replace');return r.stdout
s=json.loads((Path(__file__).parent/'teedy-kubernetes.json').read_text(encoding='utf-8'))
image=os.environ['TEEDY_HUB_IMAGE'];next(x for x in s['items'] if x['kind']=='Deployment')['spec']['template']['spec']['containers'][0]['image']=image
k(['apply','-f','-'],json.dumps(s).encode());k(['-n','software-engineering','rollout','status','deployment/teedy','--timeout=300s'])
client=urllib.request.build_opener(urllib.request.ProxyHandler({}))
for url in ['http://127.0.0.1:8888/api/app','http://192.168.59.100:30088/api/app']:
 for attempt in range(60):
  try:
   with client.open(url,timeout=5) as r:assert r.status==200
   break
  except Exception:
   if attempt==59:raise
   time.sleep(2)
deploy=json.loads(k(['-n','software-engineering','get','deploy','teedy','-o','json']));assert deploy['status']['availableReplicas']==1
Path(os.environ['WORKSPACE'],'ci-teedy-deployment.json').write_text(json.dumps({'image':image,'docker_http':200,'kubernetes_http':200,'available_replicas':1,'persistent_volume_claim':'teedy-data','result':'passed'},indent=2),encoding='utf-8')
print('Teedy Docker and Kubernetes deployment verified:',image)

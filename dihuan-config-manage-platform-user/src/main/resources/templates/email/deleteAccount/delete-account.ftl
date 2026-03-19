<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注销账号验证码</title>
    <style>
        body { font-family: 'Noto Sans SC', Arial, sans-serif; line-height: 1.6; color: #333; background-color: #f5f5f5; margin: 0; padding: 0; }
        .container { max-width: 1000px; margin: 0 auto; padding: 20px; }
        .card { background-color: #fff; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.05); overflow: hidden; }
        .header { background: linear-gradient(135deg, #3b82f6, #2563eb); padding: 30px 20px 10px; text-align: center; position: relative; overflow: hidden; }
        .header img { position: absolute; top: 0; left: 0; height: 100%; z-index: 0; opacity: 0.7; }
        .logo, .header h1 { position: relative; z-index: 1; }
        .logo { font-size: 24px; font-weight: 700; margin-bottom: 10px; color: #fff; }
        .header h1 { font-size: 1.5rem; font-weight: 700; color: #fff; margin: 0; }
        .verification-code { font-size: 32px; font-weight: 700; letter-spacing: 8px; color: #2563eb; background-color: #f0f7ff; padding: 15px 20px; border-radius: 8px; display: inline-block; margin: 20px 0; }
        .content { padding: 30px; }
        .footer { padding: 20px; text-align: center; color: #666; font-size: 14px; border-top: 1px solid #eee; }
        .text-center { text-align: center; }
        .mb-4 { margin-bottom: 1rem; }
        .mb-6 { margin-bottom: 1.5rem; }
        .mt-6 { margin-top: 1.5rem; }
        .text-sm { font-size: 0.875rem; }
        .text-gray-500 { color: #6b7280; }
    </style>
</head>
<body>
<div class="container">
    <div class="card">
        <div class="header">
            <img src="cid:dihuanImage" alt="">
            <div class="logo">迪幻配置管理平台</div>
            <h1>注销账号验证</h1>
        </div>
        <div class="content">
            <p class="mb-4">尊敬的${name!''}，您好：</p>
            <p class="mb-6">我们收到了您注销账号的请求。请使用以下验证码继续操作（注销后账号将无法恢复，请谨慎操作）：</p>
            <div class="text-center">
                <div class="verification-code">${verificationCode}</div>
            </div>
            <p class="mb-6 text-sm text-gray-500">此验证码将在 <strong>${ttl} 分钟</strong> 后失效。如非本人操作，请忽略此邮件并尽快修改密码。</p>
            <p class="mt-6 text-sm text-gray-500">请勿将验证码透露给他人。</p>
        </div>
        <div class="footer">
            <p>© 迪幻配置管理平台</p>
        </div>
    </div>
</div>
</body>
</html>

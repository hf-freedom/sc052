const express = require('express');
const cors = require('cors');
const path = require('path');

const app = express();
const PORT = 3001;

app.use(cors());
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

app.listen(PORT, () => {
    console.log('==========================================');
    console.log('  前端服务器启动成功!');
    console.log('  前端端口: 3001');
    console.log('  访问地址: http://localhost:3001');
    console.log('==========================================');
});

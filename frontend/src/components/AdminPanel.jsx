import React from 'react';

const AdminPanel = () => {
  return (
    <div style={{ padding: '40px', background: 'white', borderRadius: '10px', margin: '20px 0' }}>
      <h2 style={{ textAlign: 'center', marginBottom: '30px' }}>Admin Dashboard</h2>
      
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '20px' }}>
        <div style={{ background: '#f8f9fa', padding: '20px', borderRadius: '10px', textAlign: 'center' }}>
          <h3>User Management</h3>
          <p>View and manage all users</p>
          <p><strong>Admin Feature Required</strong></p>
        </div>
        
        <div style={{ background: '#f8f9fa', padding: '20px', borderRadius: '10px', textAlign: 'center' }}>
          <h3>Product Management</h3>
          <p>Add, edit, delete products</p>
          <p><strong>Admin Feature Required</strong></p>
        </div>
        
        <div style={{ background: '#f8f9fa', padding: '20px', borderRadius: '10px', textAlign: 'center' }}>
          <h3>Order Management</h3>
          <p>View and update order status</p>
          <p><strong>Admin Feature Required</strong></p>
        </div>
        
        <div style={{ background: '#f8f9fa', padding: '20px', borderRadius: '10px', textAlign: 'center' }}>
          <h3>Reports</h3>
          <p>View business analytics</p>
          <p><strong>Admin Feature Required</strong></p>
        </div>
      </div>
      
      <div style={{ marginTop: '30px', textAlign: 'center', background: '#e7f3ff', padding: '20px', borderRadius: '10px' }}>
        <p><strong>Note:</strong> All admin features show "Admin login required" message for regular customers.</p>
        <p>Only users with ADMIN role can access these management features.</p>
      </div>
    </div>
  );
};

export default AdminPanel;
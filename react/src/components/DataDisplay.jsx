import { useState } from 'react';
import { parseState } from '../utils/stateUtils';

function DataDisplay({ nodeInfo, transactions, states, title, data }) {
  // Debug: Log the data being received
  console.log('DataDisplay received:', {
    title,
    data,
    states: states ? states : [],
    statesLength: states ? states.length : 0,
    transactions: transactions ? transactions : [],
    transactionsLength: transactions ? transactions.length : 0
  });

  // Pagination state
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 10;

  // Calculate pagination for transactions
  const paginateTransactions = () => {
    if (!transactions || transactions.length === 0) return [];
    
    const indexOfLastItem = currentPage * itemsPerPage;
    const indexOfFirstItem = indexOfLastItem - itemsPerPage;
    return transactions.slice(indexOfFirstItem, indexOfLastItem);
  };

  // Calculate pagination for states
  const paginateStates = () => {
    if (!states || states.length === 0) return [];
    
    const indexOfLastItem = currentPage * itemsPerPage;
    const indexOfFirstItem = indexOfLastItem - itemsPerPage;
    return states.slice(indexOfFirstItem, indexOfLastItem);
  };

  // Calculate total pages
  const totalPages = () => {
    if (data === 'transactions' && transactions) {
      return Math.ceil(transactions.length / itemsPerPage);
    } else if ((data === 'states' || data === 'cash' || data === 'securities') && states) {
      return Math.ceil(states.length / itemsPerPage);
    }
    return 1;
  };

  // Change page
  const handlePageChange = (pageNumber) => {
    setCurrentPage(pageNumber);
  };

  // Generate pagination buttons
  const renderPagination = () => {
    const pages = [];
    const total = totalPages();
    
    if (total <= 1) return null;
    
    for (let i = 1; i <= total; i++) {
      pages.push(
        <button
          key={i}
          onClick={() => handlePageChange(i)}
          className={`pagination-number ${currentPage === i ? 'active' : ''}`}
        >
          {i}
        </button>
      );
    }
    
    return (
      <div className="pagination">
        <div className="pagination-numbers">
          {pages}
        </div>
      </div>
    );
  };

  return (
    <div className="section">
      <h2>{title}</h2>
      <div className="card">
        {data === 'nodeInfo' ? (
          <p>{nodeInfo || 'No node information available'}</p>
        ) : data === 'transactions' ? (
          transactions && transactions.length > 0 ? (
            <>
              <ul>
                {paginateTransactions().map((tx, index) => (
                  <li key={index}>{tx}</li>
                ))}
              </ul>
              {renderPagination()}
            </>
          ) : (
            <p>No transactions available</p>
          )
        ) : (data === 'states' || data === 'cash' || data === 'securities') ? (
          Array.isArray(states) && states.length > 0 ? (
            <>
              <div className="states-container">
                {paginateStates().map((state, index) => {
                  const parsedState = parseState(state);
                  return (
                    <div key={index} className="state-item">
                      <div className="state-type">{parsedState.type}</div>
                      <div className="state-fields">
                        {Object.entries(parsedState.fields).map(([key, value]) => (
                          <div key={key} className="state-field">
                            <span className="field-label">{key}:</span>
                            <span className="field-value">{value}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  );
                })}
              </div>
              {renderPagination()}
            </>
          ) : (
            <p>No {data === 'cash' ? 'cash positions' : data === 'securities' ? 'securities positions' : 'states'} available</p>
          )
        ) : (
          <p>Unknown data type: {data}</p>
        )}
      </div>
    </div>
  )
}

export default DataDisplay